package com.autoarchai.avce.dto;

import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.SmellType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.UUID;

@Builder
public record ArchitectureSmellDto(
        @Schema(description = "Smell type") SmellType smellType,
        @Schema(description = "Component name") String componentName,
        @Schema(description = "Description") String description,
        @Schema(description = "Severity") FindingSeverity severity,
        @Schema(description = "Evidence") String evidence,
        @Schema(description = "Recommended fix") String recommendedFix,
        @Schema(description = "Affected element ID") UUID elementId
) {}
