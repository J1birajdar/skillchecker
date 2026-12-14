package com.skillchecker.controller;

import com.skillchecker.dto.auth.AuthResponse;
import com.skillchecker.dto.auth.LoginRequest;
import com.skillchecker.dto.auth.RecruiterDto;
import com.skillchecker.dto.auth.RegisterRequest;
import com.skillchecker.service.AuthService;
import com.skillchecker.service.RecruiterService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final RecruiterService recruiterService;

    public AuthController(AuthService authService, RecruiterService recruiterService) {
        this.authService = authService;
        this.recruiterService = recruiterService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<RecruiterDto> me() {
        return ResponseEntity.ok(recruiterService.toDto(recruiterService.getCurrentRecruiter()));
    }
}
