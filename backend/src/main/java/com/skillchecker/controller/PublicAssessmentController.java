package com.skillchecker.controller;

import com.skillchecker.dto.assessment.AssessmentDetailDto;
import com.skillchecker.dto.assessment.CodeExecutionResultDto;
import com.skillchecker.dto.assessment.CodeSubmissionRequest;
import com.skillchecker.service.AssessmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/assessments")
public class PublicAssessmentController {

    private final AssessmentService assessmentService;

    public PublicAssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @GetMapping("/{accessCode}")
    public ResponseEntity<AssessmentDetailDto> loadByCode(@PathVariable String accessCode) {
        return ResponseEntity.ok(assessmentService.getPublicByAccessCode(accessCode));
    }

    @PostMapping("/{accessCode}/run")
    public ResponseEntity<CodeExecutionResultDto> runSamples(
            @PathVariable String accessCode,
            @Valid @RequestBody CodeSubmissionRequest request
    ) {
        return ResponseEntity.ok(assessmentService.runSamples(accessCode, request.taskId(), request.sourceCode()));
    }

    @PostMapping("/{accessCode}/submit")
    public ResponseEntity<CodeExecutionResultDto> submit(
            @PathVariable String accessCode,
            @Valid @RequestBody CodeSubmissionRequest request
    ) {
        return ResponseEntity.ok(assessmentService.submitSolution(accessCode, request.taskId(), request.sourceCode()));
    }
}
