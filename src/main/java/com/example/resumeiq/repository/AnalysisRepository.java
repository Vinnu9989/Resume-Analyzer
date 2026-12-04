package com.example.resumeiq.repository;

import com.example.resumeiq.entity.Analysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AnalysisRepository extends JpaRepository<Analysis, Long> {
    List<Analysis> findByUserEmailOrderByCreatedAtDesc(String email);
    Optional<Analysis> findByIdAndUserEmail(Long id, String email);
    long countByUserEmailAndCreatedAtAfter(String email, LocalDateTime since);
}
