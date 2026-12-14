package com.skillchecker.service;

import com.skillchecker.dto.assessment.AssessmentDetailDto;
import com.skillchecker.dto.assessment.CodeExecutionResultDto;
import com.skillchecker.entity.*;
import com.skillchecker.exception.BadRequestException;
import com.skillchecker.exception.ResourceNotFoundException;
import com.skillchecker.repository.AssessmentRepository;
import com.skillchecker.repository.AssessmentTaskRepository;
import com.skillchecker.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AssessmentService {

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();

    private final AssessmentRepository assessmentRepository;
    private final AssessmentTaskRepository taskRepository;
    private final SubmissionRepository submissionRepository;
    private final ProblemService problemService;
    private final CodeExecutionService executionService;

    public AssessmentService(
            AssessmentRepository assessmentRepository,
            AssessmentTaskRepository taskRepository,
            SubmissionRepository submissionRepository,
            ProblemService problemService,
            CodeExecutionService executionService
    ) {
        this.assessmentRepository = assessmentRepository;
        this.taskRepository = taskRepository;
        this.submissionRepository = submissionRepository;
        this.problemService = problemService;
        this.executionService = executionService;
    }

    @Transactional
    public AssessmentDetailDto createAssessmentForEmployee(Recruiter recruiter, Employee employee) {
        List<String> langs = Arrays.stream(employee.getResumeLanguages().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        if (langs.isEmpty()) {
            throw new BadRequestException("Employee has no resume languages configured.");
        }

        Assessment assessment = new Assessment();
        assessment.setRecruiter(recruiter);
        assessment.setEmployee(employee);
        assessment.setAccessCode(generateUniqueCode());
        assessment.setStatus("PENDING");
        assessment.setVerdict("PENDING");
        assessment.setOverallScore(0);

        Map<Long, Long> assignmentCounts = new HashMap<>();
        for (Object[] row : taskRepository.countAssignmentsByProblemForRecruiter(recruiter.getId())) {
            assignmentCounts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }

        Map<String, Long> lastByLanguage = new HashMap<>();
        for (Object[] row : taskRepository.findRecentProblemIdsByLanguageForRecruiter(recruiter.getId())) {
            lastByLanguage.putIfAbsent((String) row[0], ((Number) row[1]).longValue());
        }

        for (String lang : langs) {
            String normalizedLang = problemService.normalizeLanguage(lang);
            CodingProblem problem = problemService.pickProblemForLanguage(
                    recruiter,
                    normalizedLang,
                    assignmentCounts,
                    lastByLanguage.get(normalizedLang)
            );
            assignmentCounts.merge(problem.getId(), 1L, Long::sum);
            lastByLanguage.put(normalizedLang, problem.getId());

            AssessmentTask task = new AssessmentTask();
            task.setProblem(problem);
            task.setLanguage(problem.getLanguage());
            task.setStatus("PENDING");
            task.setTotalTests(problem.getTestCases().size());
            task.setLatestCode(problem.getStarterCode());
            assessment.addTask(task);
        }

        Assessment saved = assessmentRepository.save(assessment);
        return getByIdForRecruiter(recruiter, saved.getId());
    }

    @Transactional(readOnly = true)
    public List<AssessmentDetailDto> listForRecruiter(Recruiter recruiter) {
        return assessmentRepository.findByRecruiterIdOrderByCreatedAtDesc(recruiter.getId())
                .stream()
                .map(this::toDetailDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssessmentDetailDto getByIdForRecruiter(Recruiter recruiter, Long assessmentId) {
        Assessment a = assessmentRepository.findWithDetailsByIdAndRecruiterId(assessmentId, recruiter.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found."));
        return toDetailDto(a);
    }

    @Transactional(readOnly = true)
    public AssessmentDetailDto getPublicByAccessCode(String accessCode) {
        Assessment a = assessmentRepository.findWithDetailsByAccessCode(normalizeCode(accessCode))
                .orElseThrow(() -> new ResourceNotFoundException("Invalid or expired assessment access code."));
        return toDetailDto(a);
    }

    @Transactional(readOnly = true)
    public CodeExecutionResultDto runSamples(String accessCode, Long taskId, String sourceCode) {
        Assessment assessment = assessmentRepository.findWithDetailsByAccessCode(normalizeCode(accessCode))
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found."));
        AssessmentTask task = taskRepository.findByIdAndAssessmentId(taskId, assessment.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Task not found in this assessment."));

        CodeExecutionService.ExecutionOutcome outcome = executionService.execute(task.getProblem(), sourceCode, true);

        return new CodeExecutionResultDto(
                task.getId(),
                task.getLanguage(),
                outcome.compileSuccess(),
                outcome.compileError(),
                outcome.passedTests(),
                outcome.totalTests(),
                outcome.score(),
                outcome.score() >= 70,
                outcome.totalTimeMs(),
                assessment.getVerdict(),
                assessment.getOverallScore(),
                assessment.getStatus(),
                outcome.testResults()
        );
    }

    @Transactional
    public CodeExecutionResultDto submitSolution(String accessCode, Long taskId, String sourceCode) {
        Assessment assessment = assessmentRepository.findWithDetailsByAccessCode(normalizeCode(accessCode))
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found."));
        AssessmentTask task = taskRepository.findByIdAndAssessmentId(taskId, assessment.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Task not found in this assessment."));

        CodeExecutionService.ExecutionOutcome outcome = executionService.execute(task.getProblem(), sourceCode, false);

        Submission sub = new Submission();
        sub.setTask(task);
        sub.setLanguage(task.getLanguage());
        sub.setSourceCode(sourceCode);
        sub.setPassedTests(outcome.passedTests());
        sub.setTotalTests(outcome.totalTests());
        sub.setScore(outcome.score());
        sub.setCompileError(outcome.compileError());
        sub.setExecutionTimeMs(outcome.totalTimeMs());
        submissionRepository.save(sub);

        task.setStatus("SUBMITTED");
        task.setLatestCode(sourceCode);
        task.setPassedTests(outcome.passedTests());
        task.setTotalTests(outcome.totalTests());
        task.setBestScore(Math.max(task.getBestScore(), outcome.score()));
        task.setVerified(task.getBestScore() >= 70);
        task.setSubmittedAt(Instant.now());
        task.setLastFeedback(outcome.compileSuccess()
                ? String.format("Passed %d/%d test cases (%d%%).", outcome.passedTests(), outcome.totalTests(), outcome.score())
                : "Compilation/Syntax Error: " + outcome.compileError());
        taskRepository.save(task);

        recomputeAssessmentSummary(assessment);
        assessmentRepository.save(assessment);

        return new CodeExecutionResultDto(
                task.getId(),
                task.getLanguage(),
                outcome.compileSuccess(),
                outcome.compileError(),
                outcome.passedTests(),
                outcome.totalTests(),
                outcome.score(),
                task.isVerified(),
                outcome.totalTimeMs(),
                assessment.getVerdict(),
                assessment.getOverallScore(),
                assessment.getStatus(),
                outcome.testResults()
        );
    }

    private void recomputeAssessmentSummary(Assessment assessment) {
        List<AssessmentTask> tasks = assessment.getTasks();
        int totalScore = 0;
        long submittedCount = 0;
        long verifiedCount = 0;

        for (AssessmentTask t : tasks) {
            totalScore += t.getBestScore();
            if ("SUBMITTED".equals(t.getStatus())) submittedCount++;
            if (t.isVerified()) verifiedCount++;
        }

        int overall = tasks.isEmpty() ? 0 : (int) Math.round((double) totalScore / tasks.size());
        assessment.setOverallScore(overall);

        if (submittedCount == 0) {
            assessment.setStatus("PENDING");
            assessment.setVerdict("PENDING");
        } else if (submittedCount < tasks.size()) {
            assessment.setStatus("IN_PROGRESS");
            assessment.setVerdict(verifiedCount > 0 ? "PARTIAL" : "PENDING");
        } else {
            assessment.setStatus("COMPLETED");
            assessment.setCompletedAt(Instant.now());
            if (verifiedCount == tasks.size() && overall >= 70) {
                assessment.setVerdict("VERIFIED");
            } else if (verifiedCount > 0 || overall >= 40) {
                assessment.setVerdict("PARTIAL");
            } else {
                assessment.setVerdict("FAILED");
            }
        }
    }

    private String generateUniqueCode() {
        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder sb = new StringBuilder("SC-");
            for (int i = 0; i < 6; i++) {
                sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            }
            String candidate = sb.toString();
            if (assessmentRepository.findWithDetailsByAccessCode(candidate).isEmpty()) {
                return candidate;
            }
        }
        return "SC-" + System.currentTimeMillis();
    }

    private String normalizeCode(String code) {
        return code == null ? "" : code.trim().toUpperCase();
    }

    public AssessmentDetailDto toDetailDto(Assessment a) {
        Employee emp = a.getEmployee();
        List<String> resumeLangs = Arrays.stream(emp.getResumeLanguages().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        List<AssessmentDetailDto.TaskDetailDto> taskDtos = a.getTasks().stream()
                .map(t -> {
                    CodingProblem p = t.getProblem();
                    List<AssessmentDetailDto.SampleCaseDto> samples = p.getTestCases().stream()
                            .filter(ProblemTestCase::isSample)
                            .map(tc -> new AssessmentDetailDto.SampleCaseDto(tc.getInputData(), tc.getExpectedOutput()))
                            .toList();
                    return new AssessmentDetailDto.TaskDetailDto(
                            t.getId(), t.getLanguage(), t.getStatus(), t.getBestScore(),
                            t.getPassedTests(), t.getTotalTests(), t.isVerified(),
                            t.getLatestCode(), t.getLastFeedback(), t.getSubmittedAt(),
                            p.getId(), p.getTitle(), p.getDifficulty(), p.getDescription(),
                            p.getStarterCode(), samples
                    );
                })
                .toList();

        return new AssessmentDetailDto(
                a.getId(), a.getAccessCode(), a.getStatus(), a.getOverallScore(), a.getVerdict(),
                a.getCreatedAt(), a.getCompletedAt(),
                emp.getFullName(), emp.getEmail(), emp.getRoleTitle(), emp.getDepartment(),
                resumeLangs, taskDtos
        );
    }
}
