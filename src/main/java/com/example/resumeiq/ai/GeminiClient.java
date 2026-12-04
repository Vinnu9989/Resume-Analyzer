package com.example.resumeiq.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** Calls Google's Gemini REST API (generateContent) and asks for JSON output. */
@Component
@ConditionalOnProperty(name = "ai.provider", havingValue = "gemini")
public class GeminiClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private final RestClient http;
    private final String apiKey;
    private final String model;

    public GeminiClient(@Value("${ai.gemini.api-key}") String apiKey,
                        @Value("${ai.gemini.model}") String model) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "ai.provider=gemini but ai.gemini.api-key is empty. Set it in application-local.properties");
        }
        this.apiKey = apiKey.trim();
        this.model = model.trim();

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(60_000);
        this.http = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                .requestFactory(factory)
                .build();
    }

    @Override
    public String generateJson(String systemPrompt, String userPrompt) {
        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))),
                "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", userPrompt)))),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "temperature", 0.3));

        try {
            GeminiResponse res = http.post()
                    .uri("/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey) // key goes in a header, never in the URL or logs
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(GeminiResponse.class);

            String text = extractText(res);
            if (text == null || text.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "The AI returned an empty answer. Please try again.");
            }
            return text;

        } catch (RestClientResponseException e) {
            int status = e.getStatusCode().value();
            log.warn("Gemini API error {}: {}", status, e.getResponseBodyAsString());
            if (status == 429) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "The AI service is busy or the free quota is used up. Please try again later.");
            }
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "The AI service rejected the request (HTTP " + status
                            + "). Check your API key and model name in the server settings.");
        } catch (ResourceAccessException e) {
            log.warn("Gemini API unreachable or timed out: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT,
                    "The AI service did not respond in time. Please try again.");
        }
    }

    private String extractText(GeminiResponse res) {
        if (res == null || res.candidates() == null || res.candidates().isEmpty()) return null;
        Content content = res.candidates().get(0).content();
        if (content == null || content.parts() == null || content.parts().isEmpty()) return null;
        return content.parts().get(0).text();
    }

    // Only the parts of Gemini's response that we need
    record GeminiResponse(List<Candidate> candidates) {}
    record Candidate(Content content) {}
    record Content(List<Part> parts) {}
    record Part(String text) {}
}
