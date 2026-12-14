package com.skillchecker.dto.employee;

import java.time.Instant;
import java.util.List;

public record EmployeeDto(
        Long id,
        String fullName,
        String email,
        String roleTitle,
        String department,
        List<String> resumeLanguages,
        String latestAccessCode,
        String latestVerdict,
        Integer latestScore,
        Instant createdAt
) {}
