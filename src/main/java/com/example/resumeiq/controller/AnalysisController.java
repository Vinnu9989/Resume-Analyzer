package com.example.resumeiq.controller;

import com.example.resumeiq.dto.AnalysisRequest;
import com.example.resumeiq.dto.AnalysisResponse;
import com.example.resumeiq.service.AnalysisService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analyses")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping
    public AnalysisResponse analyze(Authentication auth, @Valid @RequestBody AnalysisRequest request) {
        return analysisService.analyze(auth.getName(), request);
    }

    @GetMapping
    public List<AnalysisResponse> history(Authentication auth) {
        return analysisService.history(auth.getName());
    }

    @GetMapping("/{id}")
    public AnalysisResponse getOne(Authentication auth, @PathVariable Long id) {
        return analysisService.getOne(auth.getName(), id);
    }

    @DeleteMapping("/{id}")
    public void delete(Authentication auth, @PathVariable Long id) {
        analysisService.delete(auth.getName(), id);
    }
}
