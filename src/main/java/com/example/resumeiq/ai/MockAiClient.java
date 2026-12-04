package com.example.resumeiq.ai;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Returns a fixed sample answer so you can test the whole app without an API key. */
@Component
@ConditionalOnProperty(name = "ai.provider", havingValue = "mock", matchIfMissing = true)
public class MockAiClient implements AiClient {

    @Override
    public String generateJson(String systemPrompt, String userPrompt) {
        return """
            {
              "matchScore": 72,
              "summary": "[MOCK] Solid Java and Spring Boot foundation. Add cloud and testing experience to be a stronger match.",
              "matchedSkills": ["Java", "Spring Boot", "MySQL", "REST APIs"],
              "missingSkills": ["Docker", "AWS", "JUnit / Mockito", "CI/CD"],
              "strengths": ["Hands-on full stack projects", "JWT security and role-based access"],
              "improvements": [
                "Add measurable results to each project bullet",
                "Mention unit testing and tools you used",
                "Add a short skills section that mirrors the job description"
              ],
              "interviewQuestions": [
                {"question": "How does JWT authentication work in your project?", "tip": "Explain login, token creation, the filter, and the Authorization header."},
                {"question": "What does @Transactional do?", "tip": "Mention rollback on failure and give an example from your order flow."},
                {"question": "How would you containerize this app?", "tip": "Talk about a Dockerfile and environment variables for secrets."}
              ]
            }
            """;
    }
}
