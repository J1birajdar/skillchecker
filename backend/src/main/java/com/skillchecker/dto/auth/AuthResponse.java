package com.skillchecker.dto.auth;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        RecruiterDto recruiter
) {}
