package com.autoarchai.reasoning.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
@Schema(description = "Complete reasoning result for a document")
public record ReasoningResultDto(
        @Schema(description = "Reasoning session ID") UUID sessionId,
        @Schema(description = "Document ID") UUID documentId,
        @Schema(description = "Project ID") UUID projectId,
        @Schema(description = "AI provider used") String aiProvider,
        @Schema(description = "Prompt template version") String promptVersion,
        @Schema(description = "Processing time in milliseconds") long processingTimeMs,
        @Schema(description = "Estimated token usage") int tokenUsage,
        @Schema(description = "Whether validation passed") boolean validated,
        @Schema(description = "Number of requirements analyzed") int requirementsAnalyzed,
        @Schema(description = "Reasoning observations found") List<RequirementIssueDto> observations
) {}
