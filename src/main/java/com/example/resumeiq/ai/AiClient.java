package com.example.resumeiq.ai;

/**
 * Anything that can turn a prompt into a JSON answer.
 * Implementations: GeminiClient (real AI) and MockAiClient (no key needed).
 * The rest of the app depends only on this interface, so the provider can be swapped easily.
 */
public interface AiClient {
    String generateJson(String systemPrompt, String userPrompt);
}
