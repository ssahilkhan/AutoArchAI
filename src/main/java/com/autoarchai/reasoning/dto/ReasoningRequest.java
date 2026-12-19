package com.autoarchai.reasoning.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(description = "Request to start requirement reasoning")
public record ReasoningRequest(
        @Schema(description = "AI provider to use (openai, ollama, mock)", example = "mock")
        @Size(max = 50)
        String provider,

        @Schema(description = "Prompt template ID (requirement-analysis, cross-reference-validation, consistency-check, completeness-check)",
                example = "requirement-analysis")
        @Size(max = 100)
        String promptTemplate
) {

    public ReasoningRequest() {
        this(null, null);
    }

    public ReasoningRequest(String provider, String promptTemplate) {
        this.provider = provider;
        this.promptTemplate = promptTemplate;
    }

}
