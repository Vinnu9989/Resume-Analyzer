package com.example.resumeiq.dto;

import java.time.LocalDateTime;

public record AnalysisResponse(Long id, String jobTitle, int matchScore,
                               LocalDateTime createdAt, AnalysisResult result) {
}
