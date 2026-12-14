package com.skillchecker.dto.assessment;

import java.util.List;

public record CodeExecutionResultDto(
        Long taskId,
        String language,
        boolean compileSuccess,
        String compileError,
        int passedTests,
        int totalTests,
        int score,
        boolean verified,
        long executionTimeMs,
        String verdict,
        int assessmentOverallScore,
        String assessmentStatus,
        List<TestCaseRunDto> results
) {
    public record TestCaseRunDto(
            int index,
            boolean sample,
            boolean passed,
            String input,
            String expectedOutput,
            String actualOutput,
            String errorMessage,
            long timeMs
    ) {}
}
