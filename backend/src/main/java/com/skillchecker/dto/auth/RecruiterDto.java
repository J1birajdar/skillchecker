package com.skillchecker.dto.auth;

import java.time.Instant;

public record RecruiterDto(
        Long id,
        String fullName,
        String email,
        String companyName,
        Instant createdAt
) {}
