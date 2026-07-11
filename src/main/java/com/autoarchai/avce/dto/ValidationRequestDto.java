package com.autoarchai.avce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Validation request for architecture model")
public class ValidationRequestDto {

    @NotNull(message = "Project ID is required")
    @Schema(description = "Project identifier", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID projectId;

    @NotNull(message = "Model ID is required")
    @Schema(description = "Architecture model identifier", requiredMode = Schema.RequiredMode.REQUIRED)
    private UUID modelId;
}
