package com.autoarchai.avce.dto;

import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.RiskCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record RiskAssessmentDto(
        @Schema(description = "Risk category") RiskCategory riskCategory,
        @Schema(description = "Risk score (0-100)") Double riskScore,
        @Schema(description = "Impact score (0-10)") Double impact,
        @Schema(description = "Likelihood score (0-10)") Double likelihood,
        @Schema(description = "Risk description") String description,
        @Schema(description = "Mitigation strategy") String mitigation,
        @Schema(description = "Affected components") String affectedComponents
) {}
