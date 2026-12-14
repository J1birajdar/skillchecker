package com.skillchecker.dto.problem;

import java.util.List;

public record ProblemDto(
        Long id,
        String title,
        String language,
        String difficulty,
        String description,
        String starterCode,
        String setupSql,
        boolean systemDefault,
        List<TestCaseDto> testCases
) {
    public record TestCaseDto(
            Long id,
            String inputData,
            String expectedOutput,
            boolean sample
    ) {}
}
