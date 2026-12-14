package com.skillchecker.service;

import com.skillchecker.dto.problem.CreateProblemRequest;
import com.skillchecker.dto.problem.ProblemDto;
import com.skillchecker.entity.CodingProblem;
import com.skillchecker.entity.ProblemTestCase;
import com.skillchecker.entity.Recruiter;
import com.skillchecker.exception.BadRequestException;
import com.skillchecker.exception.ResourceNotFoundException;
import com.skillchecker.repository.CodingProblemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.*;

@Service
public class ProblemService {

    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("Java", "Python", "JavaScript", "SQL");
    private final CodingProblemRepository problemRepository;
    private final SecureRandom random = new SecureRandom();

    public ProblemService(CodingProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Transactional(readOnly = true)
    public List<ProblemDto> listProblems(Recruiter recruiter) {
        return problemRepository.findAvailableForRecruiter(recruiter.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public ProblemDto createProblem(Recruiter recruiter, CreateProblemRequest req) {
        String normalizedLang = normalizeLanguage(req.language());
        CodingProblem problem = new CodingProblem();
        problem.setRecruiter(recruiter);
        problem.setTitle(req.title().trim());
        problem.setLanguage(normalizedLang);
        problem.setDifficulty(req.difficulty().trim().toUpperCase());
        problem.setDescription(req.description().trim());
        problem.setStarterCode(req.starterCode());
        problem.setSetupSql(req.setupSql());
        problem.setSystemDefault(false);

        int idx = 1;
        for (CreateProblemRequest.TestCaseInput tcIn : req.testCases()) {
            ProblemTestCase tc = new ProblemTestCase();
            tc.setInputData(tcIn.inputData());
            tc.setExpectedOutput(tcIn.expectedOutput());
            tc.setSample(tcIn.sample());
            tc.setSortOrder(idx++);
            problem.addTestCase(tc);
        }

        return toDto(problemRepository.save(problem));
    }

    @Transactional
    public void deleteProblem(Recruiter recruiter, Long id) {
        CodingProblem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coding problem not found."));
        if (problem.isSystemDefault() || problem.getRecruiter() == null
                || !problem.getRecruiter().getId().equals(recruiter.getId())) {
            throw new BadRequestException("System default problems or problems owned by another account cannot be deleted.");
        }
        problemRepository.delete(problem);
    }

    public CodingProblem pickProblemForLanguage(
            Recruiter recruiter,
            String rawLanguage,
            Map<Long, Long> assignmentCounts,
            Long lastAssignedProblemId
    ) {
        String lang = normalizeLanguage(rawLanguage);
        List<CodingProblem> pool = problemRepository.findByLanguageForRecruiter(lang, recruiter.getId());
        if (pool.isEmpty()) {
            throw new BadRequestException("No coding problems configured for language: " + lang);
        }
        if (pool.size() == 1) {
            return pool.get(0);
        }

        // Prefer problems assigned fewest times so every employee gets a distinct challenge
        long minCount = pool.stream()
                .mapToLong(p -> assignmentCounts.getOrDefault(p.getId(), 0L))
                .min()
                .orElse(0L);

        List<CodingProblem> candidates = pool.stream()
                .filter(p -> assignmentCounts.getOrDefault(p.getId(), 0L) == minCount)
                .toList();

        // Also avoid repeating the immediately preceding employee's problem when alternatives exist
        if (lastAssignedProblemId != null) {
            List<CodingProblem> nonRepeated = candidates.stream()
                    .filter(p -> !p.getId().equals(lastAssignedProblemId))
                    .toList();
            if (!nonRepeated.isEmpty()) {
                candidates = nonRepeated;
            }
        }

        return candidates.get(random.nextInt(candidates.size()));
    }

    public String normalizeLanguage(String raw) {
        if (raw == null) throw new BadRequestException("Language cannot be empty.");
        String trimmed = raw.trim();
        for (String lang : SUPPORTED_LANGUAGES) {
            if (lang.equalsIgnoreCase(trimmed)) {
                return lang;
            }
        }
        throw new BadRequestException("Unsupported language '" + raw + "'. Supported languages: Java, Python, JavaScript, SQL.");
    }

    public ProblemDto toDto(CodingProblem p) {
        List<ProblemDto.TestCaseDto> cases = p.getTestCases().stream()
                .map(tc -> new ProblemDto.TestCaseDto(tc.getId(), tc.getInputData(), tc.getExpectedOutput(), tc.isSample()))
                .toList();
        return new ProblemDto(
                p.getId(), p.getTitle(), p.getLanguage(), p.getDifficulty(),
                p.getDescription(), p.getStarterCode(), p.getSetupSql(),
                p.isSystemDefault(), cases
        );
    }
}
