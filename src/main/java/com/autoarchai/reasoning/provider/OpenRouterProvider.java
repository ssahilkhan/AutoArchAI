package com.autoarchai.reasoning.provider;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@ConditionalOnProperty(name = "app.ai.openrouter.enabled", havingValue = "true")
@Slf4j
public class OpenRouterProvider implements AIProvider {

    static final String ENV_KEY = "OPENROUTER_API_KEY";

    private final String apiKey;
    private final String model;
    private final String endpoint;
    private final RestTemplate restTemplate;

    public OpenRouterProvider(
            @Value("${app.ai.openrouter.model:openai/gpt-4o}") String model,
            @Value("${app.ai.openrouter.endpoint:https://openrouter.ai/api/v1/chat/completions}") String endpoint) {
        this(readKeyFromEnv(), model, endpoint);
    }

    OpenRouterProvider(String apiKey, String model, String endpoint) {
        this.apiKey = apiKey;
        this.model = model;
        this.endpoint = endpoint;
        this.restTemplate = new RestTemplate();
    }

    @PostConstruct
    void init() {
        if (apiKey != null) {
            log.info("OpenRouterProvider initialized with model: {}", model);
        } else {
            log.warn("OpenRouterProvider not configured - environment variable {} is not set. AI reasoning will be disabled.", ENV_KEY);
        }
    }

    @Override
    public String analyze(String systemPrompt, String userPrompt) {
        if (apiKey == null) {
            log.warn("OpenRouter API key not configured, returning empty observations");
            return createFallbackResponse();
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            headers.set("HTTP-Referer", "https://github.com/autoarchai/autoarchai");
            headers.set("X-Title", "AutoArchAI");

            String body = String.format("""
                    {
                      "model": "%s",
                      "messages": [
                        {"role": "system", "content": %s},
                        {"role": "user", "content": %s}
                      ]
                    }
                    """, model, escapeJson(systemPrompt), escapeJson(userPrompt));

            HttpEntity<String> request = new HttpEntity<>(body, headers);
            ResponseEntity<OpenRouterResponse> response = restTemplate.postForEntity(endpoint, request, OpenRouterResponse.class);
            OpenRouterResponse resp = response.getBody();

            if (resp != null && resp.choices() != null && !resp.choices().isEmpty()) {
                String content = resp.choices().get(0).message().content();
                return content != null ? content : createFallbackResponse();
            }
            return createFallbackResponse();
        } catch (Exception e) {
            log.error("OpenRouter API call failed: {}", e.getMessage());
            return createFallbackResponse();
        }
    }

    @Override
    public boolean isAvailable() {
        return apiKey != null;
    }

    @Override
    public String getProviderName() {
        return "openrouter";
    }

    @Override
    public int estimateTokenCount(String text) {
        return (int) (text.length() / 4.0);
    }

    private static String readKeyFromEnv() {
        String key = System.getenv(ENV_KEY);
        if (key == null || key.isBlank()) {
            return null;
        }
        return key;
    }

    private String escapeJson(String value) {
        if (value == null) return "\"\"";
        return "\"" + value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t") + "\"";
    }

    private String createFallbackResponse() {
        return """
                {"observations":[],"error":"OpenRouter provider not available or not configured"}""";
    }

    private record OpenRouterResponse(java.util.List<Choice> choices) {}
    private record Choice(Message message) {}
    private record Message(String content) {}
}
