package com.skillchecker.dto.problem;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateProblemRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "Language is required") String language,
        @NotBlank(message = "Difficulty is required") String difficulty,
        @NotBlank(message = "Problem description is required") String description,
        @NotBlank(message = "Starter code is required") String starterCode,
        String setupSql,
        @NotEmpty(message = "At least one test case is required") @Valid
        List<TestCaseInput> testCases
) {
    public record TestCaseInput(
            @NotBlank(message = "Test input is required") String inputData,
            @NotBlank(message = "Expected output is required") String expectedOutput,
            boolean sample
    ) {}
}
