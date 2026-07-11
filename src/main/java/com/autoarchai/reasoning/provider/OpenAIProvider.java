package com.autoarchai.reasoning.provider;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@ConditionalOnProperty(name = "app.ai.openai.enabled", havingValue = "true")
@Slf4j
public class OpenAIProvider implements AIProvider {

    private final String apiKey;
    private final String model;
    private final String endpoint;
    private final RestTemplate restTemplate;

    public OpenAIProvider(
            @org.springframework.beans.factory.annotation.Value("${app.ai.openai.api-key:}") String apiKey,
            @org.springframework.beans.factory.annotation.Value("${app.ai.openai.model:gpt-4}") String model,
            @org.springframework.beans.factory.annotation.Value("${app.ai.openai.endpoint:https://api.openai.com/v1/chat/completions}") String endpoint) {
        this.apiKey = apiKey;
        this.model = model;
        this.endpoint = endpoint;
        this.restTemplate = new RestTemplate();
    }

    @PostConstruct
    void init() {
        if (!apiKey.isBlank()) {
            log.info("OpenAIProvider initialized with model: {}", model);
        } else {
            log.warn("OpenAIProvider not configured - API key missing");
        }
    }

    @Override
    public String analyze(String systemPrompt, String userPrompt) {
        if (apiKey.isBlank()) {
            log.warn("OpenAI API key not configured, falling back to mock response");
            return createFallbackResponse();
        }

        try {
            var request = new OpenAIRequest(model, systemPrompt, userPrompt);
            var response = restTemplate.postForObject(endpoint, request, OpenAIResponse.class);
            return response != null ? response.choices().getFirst().message().content() : createFallbackResponse();
        } catch (Exception e) {
            log.error("OpenAI API call failed: {}", e.getMessage());
            return createFallbackResponse();
        }
    }

    @Override
    public boolean isAvailable() {
        return !apiKey.isBlank();
    }

    @Override
    public String getProviderName() {
        return "openai";
    }

    @Override
    public int estimateTokenCount(String text) {
        return (int) (text.length() / 4.0);
    }

    private String createFallbackResponse() {
        return """
                {"observations":[],"error":"OpenAI provider not configured"}""";
    }

    private record OpenAIRequest(String model, String systemPrompt, String userPrompt) {}
    private record OpenAIResponse(java.util.List<Choice> choices) {}
    private record Choice(Message message) {}
    private record Message(String content) {}
}
