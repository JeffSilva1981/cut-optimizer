package com.cutoptimizer.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank
        String name,
        @NotBlank
        String company,
        @NotBlank
        @Email
        String email,
        @NotBlank
        String password
) {
}
