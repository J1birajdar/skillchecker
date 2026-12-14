package com.skillchecker.controller;

import com.skillchecker.dto.assessment.AssessmentDetailDto;
import com.skillchecker.service.AssessmentService;
import com.skillchecker.service.RecruiterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments")
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final RecruiterService recruiterService;

    public AssessmentController(AssessmentService assessmentService, RecruiterService recruiterService) {
        this.assessmentService = assessmentService;
        this.recruiterService = recruiterService;
    }

    @GetMapping
    public ResponseEntity<List<AssessmentDetailDto>> list() {
        return ResponseEntity.ok(assessmentService.listForRecruiter(recruiterService.getCurrentRecruiter()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssessmentDetailDto> getDetail(@PathVariable Long id) {
        return ResponseEntity.ok(assessmentService.getByIdForRecruiter(recruiterService.getCurrentRecruiter(), id));
    }
}
