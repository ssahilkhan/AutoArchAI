package com.autoarchai.avce.dto;

import com.autoarchai.avce.entity.CompliancePrinciple;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record ComplianceScoreDto(
        @Schema(description = "Compliance principle") CompliancePrinciple principle,
        @Schema(description = "Score (0-100)") Double score,
        @Schema(description = "Maximum possible score") Double maxScore,
        @Schema(description = "Total rules evaluated") Integer totalRules,
        @Schema(description = "Rules passed") Integer passedRules,
        @Schema(description = "Rules failed") Integer failedRules,
        @Schema(description = "Details about compliance evaluation") String details
) {}
