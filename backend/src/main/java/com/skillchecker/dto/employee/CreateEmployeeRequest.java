package com.skillchecker.dto.employee;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateEmployeeRequest(
        @NotBlank(message = "Employee name is required") String fullName,
        @NotBlank(message = "Email is required") @Email String email,
        @NotBlank(message = "Role title is required") String roleTitle,
        String department,
        @NotEmpty(message = "Select at least one language claimed on the resume")
        List<String> resumeLanguages
) {}
