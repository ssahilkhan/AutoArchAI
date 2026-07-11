package com.autoarchai.itre.dto;

import com.autoarchai.itre.entity.enums.CompatibilityStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record CompatibilityCheckResultDto(
        @Schema(description = "Overall compatibility status") CompatibilityStatus overallStatus,
        @Schema(description = "Number of compatible pairs") int compatiblePairs,
        @Schema(description = "Number of incompatible pairs") int incompatiblePairs,
        @Schema(description = "Number of warnings") int warningPairs,
        @Schema(description = "Compatibility details") List<CompatibilityDetail> details,
        @Schema(description = "Recommendations to resolve issues") List<String> recommendations
) {
    @Builder
    public record CompatibilityDetail(
            @Schema(description = "First technology") String technology1,
            @Schema(description = "Second technology") String technology2,
            @Schema(description = "Compatibility status") CompatibilityStatus status,
            @Schema(description = "Issue description") String issue,
            @Schema(description = "Suggested resolution") String resolution
    ) {}
}
