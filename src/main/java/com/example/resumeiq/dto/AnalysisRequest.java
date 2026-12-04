package com.example.resumeiq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnalysisRequest(
        @NotBlank(message = "Job title is required")
        @Size(max = 100, message = "Job title must be at most 100 characters") String jobTitle,

        @NotBlank(message = "Resume text is required")
        @Size(min = 50, max = 12000, message = "Resume text must be 50 to 12000 characters") String resumeText,

        @NotBlank(message = "Job description is required")
        @Size(min = 30, max = 8000, message = "Job description must be 30 to 8000 characters") String jobDescription) {
}
