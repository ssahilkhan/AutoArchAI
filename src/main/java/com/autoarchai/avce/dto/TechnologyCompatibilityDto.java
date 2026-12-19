package com.autoarchai.avce.dto;

import com.autoarchai.avce.entity.FindingSeverity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record TechnologyCompatibilityDto(
        @Schema(description = "First technology") String technologyA,
        @Schema(description = "Second technology") String technologyB,
        @Schema(description = "Whether compatible") Boolean isCompatible,
        @Schema(description = "Compatibility status") String compatibilityStatus,
        @Schema(description = "Description") String description,
        @Schema(description = "Recommendation") String recommendation
) {}
