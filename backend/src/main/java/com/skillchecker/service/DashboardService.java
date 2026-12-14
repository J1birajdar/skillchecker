package com.skillchecker.service;

import com.skillchecker.dto.assessment.DashboardStatsDto;
import com.skillchecker.entity.Assessment;
import com.skillchecker.entity.AssessmentTask;
import com.skillchecker.entity.Recruiter;
import com.skillchecker.repository.AssessmentRepository;
import com.skillchecker.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy").withZone(ZoneOffset.UTC);

    private final EmployeeRepository employeeRepository;
    private final AssessmentRepository assessmentRepository;

    public DashboardService(EmployeeRepository employeeRepository, AssessmentRepository assessmentRepository) {
        this.employeeRepository = employeeRepository;
        this.assessmentRepository = assessmentRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getStats(Recruiter recruiter) {
        long totalEmployees = employeeRepository.countByRecruiterId(recruiter.getId());
        List<Assessment> assessments = assessmentRepository.findByRecruiterIdOrderByCreatedAtDesc(recruiter.getId());

        long verified = 0, partial = 0, failed = 0, pending = 0;
        double completedScoreSum = 0;
        long completedCount = 0;

        Map<String, long[]> langAgg = new LinkedHashMap<>();

        for (Assessment a : assessments) {
            switch (a.getVerdict()) {
                case "VERIFIED" -> verified++;
                case "PARTIAL" -> partial++;
                case "FAILED" -> failed++;
                default -> pending++;
            }
            if (!"PENDING".equals(a.getStatus())) {
                completedScoreSum += a.getOverallScore();
                completedCount++;
            }
            for (AssessmentTask t : a.getTasks()) {
                long[] counts = langAgg.computeIfAbsent(t.getLanguage(), k -> new long[2]);
                counts[0]++;
                if (t.isVerified()) counts[1]++;
            }
        }

        double avgScore = completedCount > 0 ? Math.round((completedScoreSum / completedCount) * 10.0) / 10.0 : 0.0;

        Map<String, Long> verdictCounts = new LinkedHashMap<>();
        verdictCounts.put("VERIFIED", verified);
        verdictCounts.put("PARTIAL", partial);
        verdictCounts.put("FAILED", failed);
        verdictCounts.put("PENDING", pending);

        List<DashboardStatsDto.LanguageStat> languageStats = langAgg.entrySet().stream()
                .map(e -> {
                    long total = e.getValue()[0];
                    long pass = e.getValue()[1];
                    double rate = total > 0 ? Math.round((pass * 1000.0) / total) / 10.0 : 0.0;
                    return new DashboardStatsDto.LanguageStat(e.getKey(), total, pass, rate);
                })
                .toList();

        List<DashboardStatsDto.AssessmentSummaryDto> recent = assessments.stream()
                .limit(8)
                .map(a -> new DashboardStatsDto.AssessmentSummaryDto(
                        a.getId(),
                        a.getAccessCode(),
                        a.getEmployee().getFullName(),
                        a.getEmployee().getRoleTitle(),
                        Arrays.stream(a.getEmployee().getResumeLanguages().split(","))
                                .map(String::trim).filter(s -> !s.isEmpty()).toList(),
                        a.getStatus(),
                        a.getOverallScore(),
                        a.getVerdict(),
                        DATE_FMT.format(a.getCreatedAt())
                ))
                .toList();

        return new DashboardStatsDto(
                totalEmployees,
                assessments.size(),
                verified,
                pending,
                avgScore,
                verdictCounts,
                languageStats,
                recent
        );
    }
}
