package com.autoarchai.reasoning.provider;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.ai.mock-enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class MockAIProvider implements AIProvider {

    @PostConstruct
    public void init() {
        log.info("MockAIProvider initialized - will return simulated AI responses");
    }

    @Override
    public String analyze(String systemPrompt, String userPrompt) {
        String contextPreview = userPrompt.length() > 200
                ? userPrompt.substring(0, 200) + "..."
                : userPrompt;
        log.debug("MockAIProvider.analyze() called. System prompt: {} chars, User prompt: {} chars",
                systemPrompt.length(), contextPreview.length());

        return """
                {
                  "observations": [
                    {
                      "type": "COMPLETENESS_GAP",
                      "title": "Missing Error Handling Requirements",
                      "description": "The requirements do not specify how the system should handle error conditions or edge cases.",
                      "reason": "No explicit error handling or exception management requirements were found in the specification.",
                      "evidence": "The requirements cover normal operation flows but lack any mention of error states, recovery procedures, or fault tolerance.",
                      "supportingRequirementIds": [],
                      "confidence": 0.75,
                      "suggestion": "Consider adding requirements for error handling, exception management, and system recovery procedures."
                    },
                    {
                      "type": "AMBIGUOUS_REQUIREMENT",
                      "title": "Ambiguous Performance Target",
                      "description": "Performance requirements use vague terms like 'fast' and 'responsive' without measurable targets.",
                      "reason": "Several requirements describe performance expectations using subjective terms that cannot be objectively measured.",
                      "evidence": "Terms like 'fast response time', 'high throughput', and 'quick loading' appear without specific numeric targets.",
                      "supportingRequirementIds": [],
                      "confidence": 0.85,
                      "suggestion": "Replace subjective terms with specific, measurable targets (e.g., 'response time < 200ms for 95% of requests')."
                    },
                    {
                      "type": "DUPLICATE_REQUIREMENT",
                      "title": "Duplicate Authentication Requirements",
                      "description": "User authentication is specified in multiple places with slightly different wording.",
                      "reason": "Two or more requirements describe the same authentication behavior with different phrasings.",
                      "evidence": "Both Section 3.1 and Section 5.2 describe user login functionality with the same scope.",
                      "supportingRequirementIds": [],
                      "confidence": 0.90,
                      "suggestion": "Merge duplicate authentication requirements into a single, definitive requirement."
                    }
                  ]
                }
                """;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public String getProviderName() {
        return "mock";
    }

    @Override
    public int estimateTokenCount(String text) {
        return (int) (text.length() / 4.0);
    }

}
