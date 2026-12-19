package com.autoarchai.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record ValidationResult(
        @Schema(description = "Is the model valid") boolean valid,
        @Schema(description = "Error count") int errorCount,
        @Schema(description = "Warning count") int warningCount,
        @Schema(description = "Info count") int infoCount,
        @Schema(description = "Validation issues") List<ValidationIssue> issues) {
}
