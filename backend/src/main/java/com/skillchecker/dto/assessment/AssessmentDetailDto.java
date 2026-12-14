package com.skillchecker.dto.assessment;

import java.time.Instant;
import java.util.List;

public record AssessmentDetailDto(
        Long id,
        String accessCode,
        String status,
        int overallScore,
        String verdict,
        Instant createdAt,
        Instant completedAt,
        String employeeName,
        String employeeEmail,
        String roleTitle,
        String department,
        List<String> resumeLanguages,
        List<TaskDetailDto> tasks
) {
    public record TaskDetailDto(
            Long id,
            String language,
            String status,
            int bestScore,
            int passedTests,
            int totalTests,
            boolean verified,
            String latestCode,
            String lastFeedback,
            Instant submittedAt,
            Long problemId,
            String problemTitle,
            String difficulty,
            String problemDescription,
            String starterCode,
            List<SampleCaseDto> sampleTestCases
    ) {}

    public record SampleCaseDto(
            String inputData,
            String expectedOutput
    ) {}
}
