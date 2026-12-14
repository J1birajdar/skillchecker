package com.skillchecker.service;

import com.skillchecker.dto.auth.AuthResponse;
import com.skillchecker.dto.auth.LoginRequest;
import com.skillchecker.dto.auth.RegisterRequest;
import com.skillchecker.entity.Recruiter;
import com.skillchecker.exception.BadRequestException;
import com.skillchecker.repository.RecruiterRepository;
import com.skillchecker.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final RecruiterRepository recruiterRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RecruiterService recruiterService;

    public AuthService(
            RecruiterRepository recruiterRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RecruiterService recruiterService
    ) {
        this.recruiterRepository = recruiterRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.recruiterService = recruiterService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (recruiterRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("A recruiter account with this email already exists.");
        }
        Recruiter r = new Recruiter();
        r.setFullName(request.fullName().trim());
        r.setEmail(email);
        r.setCompanyName(request.companyName().trim());
        r.setPasswordHash(passwordEncoder.encode(request.password()));

        Recruiter saved = recruiterRepository.save(r);
        String token = jwtService.generateToken(saved.getEmail(), saved.getId());
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), recruiterService.toDto(saved));
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        Recruiter r = recruiterRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadRequestException("Invalid email or password."));
        String token = jwtService.generateToken(r.getEmail(), r.getId());
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), recruiterService.toDto(r));
    }
}
