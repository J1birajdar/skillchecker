package com.skillchecker.controller;

import com.skillchecker.dto.assessment.AssessmentDetailDto;
import com.skillchecker.dto.employee.CreateEmployeeRequest;
import com.skillchecker.dto.employee.EmployeeDto;
import com.skillchecker.service.EmployeeService;
import com.skillchecker.service.RecruiterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final RecruiterService recruiterService;

    public EmployeeController(EmployeeService employeeService, RecruiterService recruiterService) {
        this.employeeService = employeeService;
        this.recruiterService = recruiterService;
    }

    @GetMapping
    public ResponseEntity<List<EmployeeDto>> list() {
        return ResponseEntity.ok(employeeService.listEmployees(recruiterService.getCurrentRecruiter()));
    }

    @PostMapping
    public ResponseEntity<AssessmentDetailDto> createAndAssign(@Valid @RequestBody CreateEmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeService.createEmployeeWithAssessment(recruiterService.getCurrentRecruiter(), request));
    }

    @PostMapping("/{id}/assessments")
    public ResponseEntity<AssessmentDetailDto> regenerate(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeService.regenerateAssessment(recruiterService.getCurrentRecruiter(), id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.deleteEmployee(recruiterService.getCurrentRecruiter(), id);
        return ResponseEntity.noContent().build();
    }
}
