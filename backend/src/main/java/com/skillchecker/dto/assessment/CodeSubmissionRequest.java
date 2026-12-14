package com.skillchecker.dto.assessment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CodeSubmissionRequest(
        @NotNull(message = "Task ID is required") Long taskId,
        @NotBlank(message = "Source code cannot be empty") String sourceCode
) {}
