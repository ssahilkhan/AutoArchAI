package com.autoarchai.itre.dto;

import com.autoarchai.itre.entity.enums.TechnologyCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record TechnologyRecommendationDto(
        @Schema(description = "Recommendation ID") String id,
        @Schema(description = "Technology name") String technologyName,
        @Schema(description = "Technology category") TechnologyCategory category,
        @Schema(description = "Recommendation reason") String reason,
        @Schema(description = "Final confidence score (0.0-1.0)") Double confidence,
        @Schema(description = "Priority level") String priority,
        @Schema(description = "Recommendation status") String status,
        @Schema(description = "Version number") Integer version,
        @Schema(description = "Rule match score") Double ruleMatchScore,
        @Schema(description = "Architecture consistency score") Double architectureConsistencyScore,
        @Schema(description = "Requirement confidence score") Double requirementConfidenceScore,
        @Schema(description = "Decision confidence score") Double decisionConfidenceScore,
        @Schema(description = "AI agreement score") Double aiAgreementScore,
        @Schema(description = "Supporting requirement IDs") String supportingRequirementIds,
        @Schema(description = "Supporting decision IDs") String supportingDecisionIds,
        @Schema(description = "Supporting architecture element IDs") String supportingElementIds,
        @Schema(description = "Supporting rule IDs") String supportingRuleIds,
        @Schema(description = "Supporting AI observation") String supportingAiObservation,
        @Schema(description = "Alternatives") List<TechnologyAlternativeDto> alternatives,
        @Schema(description = "Explanation") RecommendationExplanationDto explanation,
        @Schema(description = "Created at") String createdAt,
        @Schema(description = "Updated at") String updatedAt
) {}
