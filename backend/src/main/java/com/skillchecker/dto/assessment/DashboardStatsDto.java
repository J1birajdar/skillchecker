package com.skillchecker.dto.assessment;

import java.util.List;
import java.util.Map;

public record DashboardStatsDto(
        long totalEmployees,
        long totalAssessments,
        long verifiedAssessments,
        long pendingAssessments,
        double averageScore,
        Map<String, Long> verdictCounts,
        List<LanguageStat> languageStats,
        List<AssessmentSummaryDto> recentAssessments
) {
    public record LanguageStat(
            String language,
            long totalTasks,
            long verifiedTasks,
            double passRate
    ) {}

    public record AssessmentSummaryDto(
            Long id,
            String accessCode,
            String employeeName,
            String roleTitle,
            List<String> resumeLanguages,
            String status,
            int overallScore,
            String verdict,
            String createdAt
    ) {}
}
