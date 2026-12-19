package com.autoarchai.avce.dto;

import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.RuleCategory;
import com.autoarchai.avce.entity.ValidationCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record ValidationFindingDto(
        @Schema(description = "Finding identifier") String findingId,
        @Schema(description = "Finding severity") FindingSeverity severity,
        @Schema(description = "Validation category") ValidationCategory category,
        @Schema(description = "Rule category for classification") RuleCategory ruleCategory,
        @Schema(description = "Rule identifier that triggered this finding") String ruleId,
        @Schema(description = "Finding description") String description,
        @Schema(description = "Affected components") List<String> affectedComponents,
        @Schema(description = "Evidence supporting this finding") String evidence,
        @Schema(description = "Recommended fix") String recommendedFix,
        @Schema(description = "Confidence score (0-1)") Double confidence,
        @Schema(description = "Affected element ID") UUID elementId,
        @Schema(description = "Affected relationship ID") UUID relationshipId,
        @Schema(description = "Traceability: related requirement IDs") List<String> requirementIds,
        @Schema(description = "Traceability: related architecture decision IDs") List<String> decisionIds,
        @Schema(description = "Traceability: related architecture element IDs") List<UUID> elementIds,
        @Schema(description = "Traceability: related technology recommendation IDs") List<String> technologyRecommendationIds
) {}
