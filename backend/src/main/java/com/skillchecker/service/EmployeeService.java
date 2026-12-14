package com.skillchecker.service;

import com.skillchecker.dto.assessment.AssessmentDetailDto;
import com.skillchecker.dto.employee.CreateEmployeeRequest;
import com.skillchecker.dto.employee.EmployeeDto;
import com.skillchecker.entity.Assessment;
import com.skillchecker.entity.Employee;
import com.skillchecker.entity.Recruiter;
import com.skillchecker.exception.BadRequestException;
import com.skillchecker.exception.ResourceNotFoundException;
import com.skillchecker.repository.AssessmentRepository;
import com.skillchecker.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AssessmentRepository assessmentRepository;
    private final ProblemService problemService;
    private final AssessmentService assessmentService;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            AssessmentRepository assessmentRepository,
            ProblemService problemService,
            AssessmentService assessmentService
    ) {
        this.employeeRepository = employeeRepository;
        this.assessmentRepository = assessmentRepository;
        this.problemService = problemService;
        this.assessmentService = assessmentService;
    }

    @Transactional
    public AssessmentDetailDto createEmployeeWithAssessment(Recruiter recruiter, CreateEmployeeRequest req) {
        String email = req.email().trim().toLowerCase();
        if (employeeRepository.existsByRecruiterIdAndEmailIgnoreCase(recruiter.getId(), email)) {
            throw new BadRequestException("An employee with this email already exists in your organization.");
        }

        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String lang : req.resumeLanguages()) {
            normalized.add(problemService.normalizeLanguage(lang));
        }

        Employee emp = new Employee();
        emp.setRecruiter(recruiter);
        emp.setFullName(req.fullName().trim());
        emp.setEmail(email);
        emp.setRoleTitle(req.roleTitle().trim());
        emp.setDepartment(req.department() != null ? req.department().trim() : null);
        emp.setResumeLanguages(String.join(", ", normalized));

        Employee saved = employeeRepository.save(emp);
        return assessmentService.createAssessmentForEmployee(recruiter, saved);
    }

    @Transactional(readOnly = true)
    public List<EmployeeDto> listEmployees(Recruiter recruiter) {
        List<Employee> list = employeeRepository.findByRecruiterIdOrderByCreatedAtDesc(recruiter.getId());
        List<EmployeeDto> result = new ArrayList<>();
        for (Employee emp : list) {
            Assessment latest = assessmentRepository.findFirstByEmployeeIdOrderByCreatedAtDesc(emp.getId()).orElse(null);
            List<String> langs = Arrays.stream(emp.getResumeLanguages().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
            result.add(new EmployeeDto(
                    emp.getId(),
                    emp.getFullName(),
                    emp.getEmail(),
                    emp.getRoleTitle(),
                    emp.getDepartment(),
                    langs,
                    latest != null ? latest.getAccessCode() : null,
                    latest != null ? latest.getVerdict() : "PENDING",
                    latest != null ? latest.getOverallScore() : null,
                    emp.getCreatedAt()
            ));
        }
        return result;
    }

    @Transactional
    public AssessmentDetailDto regenerateAssessment(Recruiter recruiter, Long employeeId) {
        Employee emp = employeeRepository.findByIdAndRecruiterId(employeeId, recruiter.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));
        return assessmentService.createAssessmentForEmployee(recruiter, emp);
    }

    @Transactional
    public void deleteEmployee(Recruiter recruiter, Long employeeId) {
        Employee emp = employeeRepository.findByIdAndRecruiterId(employeeId, recruiter.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));
        employeeRepository.delete(emp);
    }
}
