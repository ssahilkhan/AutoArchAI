package com.autoarchai.avce.dto;

import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.RuleCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record ComplianceFindingDto(
        @Schema(description = "Permanent rule identifier (e.g., SRP-001, DIP-002, CA-003)") String ruleId,
        @Schema(description = "Finding severity level") FindingSeverity severity,
        @Schema(description = "Rule category for classification") RuleCategory ruleCategory,
        @Schema(description = "Evidence supporting this finding") String evidence,
        @Schema(description = "Components affected by this finding") List<String> affectedComponents,
        @Schema(description = "Deterministic recommendation for remediation") String recommendation,
        @Schema(description = "Confidence score for this finding (0.0-1.0)") Double confidence,
        @Schema(description = "Execution time for this rule evaluation in milliseconds") Long executionTimeMs,
        @Schema(description = "Traceability: related requirement IDs") List<String> requirementIds,
        @Schema(description = "Traceability: related architecture decision IDs") List<String> decisionIds,
        @Schema(description = "Traceability: related architecture element IDs") List<UUID> elementIds,
        @Schema(description = "Traceability: related technology recommendation IDs") List<String> technologyRecommendationIds
) {}
