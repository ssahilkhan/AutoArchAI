package com.autoarchai.aqie.dto;

import com.autoarchai.aqie.entity.DebtCategory;
import com.autoarchai.aqie.entity.DebtSeverity;
import com.autoarchai.aqie.entity.RecommendationPriority;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record TechnicalDebtItemDto(
    @Schema(description = "Debt category") DebtCategory debtCategory,
    @Schema(description = "Title of the debt item") String title,
    @Schema(description = "Description of the debt") String description,
    @Schema(description = "Severity level") DebtSeverity severity,
    @Schema(description = "Impact score (0-10)") Double impact,
    @Schema(description = "Estimated effort in hours") Double estimatedEffortHours,
    @Schema(description = "Priority for resolution") RecommendationPriority priority,
    @Schema(description = "Affected components") List<String> affectedComponents,
    @Schema(description = "Supporting evidence") String evidence,
    @Schema(description = "Recommendation to address") String recommendation
) {}
