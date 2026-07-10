package com.autoarchai.reasoning.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.Map;

@Builder
@Schema(description = "Summary of requirement reasoning for a document")
public record RequirementSummaryDto(
        @Schema(description = "Total number of requirements") int totalRequirements,
        @Schema(description = "Number of functional requirements") int functionalCount,
        @Schema(description = "Number of non-functional requirements") int nonFunctionalCount,
        @Schema(description = "Number of business rules") int businessRuleCount,
        @Schema(description = "Number of constraints") int constraintCount,
        @Schema(description = "Number of external interface requirements") int externalInterfaceCount,
        @Schema(description = "Total issues found") int totalIssues,
        @Schema(description = "Issues by type") Map<String, Integer> issuesByType,
        @Schema(description = "Average confidence score") double averageConfidence,
        @Schema(description = "Latest reasoning session ID") String latestSessionId,
        @Schema(description = "Whether validation passed") boolean validated
) {}
