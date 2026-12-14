package com.skillchecker.service;

import com.skillchecker.dto.auth.RecruiterDto;
import com.skillchecker.entity.Recruiter;
import com.skillchecker.exception.UnauthorizedException;
import com.skillchecker.repository.RecruiterRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;

    public RecruiterService(RecruiterRepository recruiterRepository) {
        this.recruiterRepository = recruiterRepository;
    }

    public Recruiter getCurrentRecruiter() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new UnauthorizedException("Recruiter authentication is required.");
        }
        return recruiterRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("Recruiter account not found."));
    }

    public RecruiterDto toDto(Recruiter r) {
        return new RecruiterDto(r.getId(), r.getFullName(), r.getEmail(), r.getCompanyName(), r.getCreatedAt());
    }
}
