package com.autoarchai.reasoning.provider;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@ConditionalOnProperty(name = "app.ai.ollama.enabled", havingValue = "true")
@Slf4j
public class OllamaProvider implements AIProvider {

    private final String endpoint;
    private final String model;
    private final RestTemplate restTemplate;

    public OllamaProvider(
            @org.springframework.beans.factory.annotation.Value("${app.ai.ollama.endpoint:http://localhost:11434/api/generate}") String endpoint,
            @org.springframework.beans.factory.annotation.Value("${app.ai.ollama.model:llama3}") String model) {
        this.endpoint = endpoint;
        this.model = model;
        this.restTemplate = new RestTemplate();
    }

    @PostConstruct
    void init() {
        log.info("OllamaProvider initialized with model: {} at endpoint: {}", model, endpoint);
    }

    @Override
    public String analyze(String systemPrompt, String userPrompt) {
        try {
            String fullPrompt = systemPrompt + "\n\n" + userPrompt;
            var request = new OllamaRequest(model, fullPrompt);
            var response = restTemplate.postForObject(endpoint, request, OllamaResponse.class);
            return response != null ? response.response() : createFallbackResponse();
        } catch (Exception e) {
            log.error("Ollama API call failed: {}", e.getMessage());
            return createFallbackResponse();
        }
    }

    @Override
    public boolean isAvailable() {
        try {
            restTemplate.getForObject(
                    endpoint.replace("/api/generate", ""),
                    String.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getProviderName() {
        return "ollama";
    }

    @Override
    public int estimateTokenCount(String text) {
        return (int) (text.length() / 4.0);
    }

    private String createFallbackResponse() {
        return """
                {"observations":[],"error":"Ollama provider not available"}""";
    }

    private record OllamaRequest(String model, String prompt) {}
    private record OllamaResponse(String response) {}
}
