package com.example.resumeiq.dto;

import java.util.List;

/** The structured answer we ask the AI to produce (parsed from its JSON output). */
public record AnalysisResult(
        int matchScore,
        String summary,
        List<String> matchedSkills,
        List<String> missingSkills,
        List<String> strengths,
        List<String> improvements,
        List<InterviewQuestion> interviewQuestions) {

    public record InterviewQuestion(String question, String tip) {
    }
}
