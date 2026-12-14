package com.skillchecker.controller;

import com.skillchecker.dto.problem.CreateProblemRequest;
import com.skillchecker.dto.problem.ProblemDto;
import com.skillchecker.service.ProblemService;
import com.skillchecker.service.RecruiterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {

    private final ProblemService problemService;
    private final RecruiterService recruiterService;

    public ProblemController(ProblemService problemService, RecruiterService recruiterService) {
        this.problemService = problemService;
        this.recruiterService = recruiterService;
    }

    @GetMapping
    public ResponseEntity<List<ProblemDto>> list() {
        return ResponseEntity.ok(problemService.listProblems(recruiterService.getCurrentRecruiter()));
    }

    @PostMapping
    public ResponseEntity<ProblemDto> create(@Valid @RequestBody CreateProblemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(problemService.createProblem(recruiterService.getCurrentRecruiter(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        problemService.deleteProblem(recruiterService.getCurrentRecruiter(), id);
        return ResponseEntity.noContent().build();
    }
}
