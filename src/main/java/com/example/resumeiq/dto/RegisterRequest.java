package com.example.resumeiq.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Email is required") @Email(message = "Invalid email") String email,
        @NotBlank @Size(min = 6, message = "Password must be at least 6 characters") String password) {
}
