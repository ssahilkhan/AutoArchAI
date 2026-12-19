package com.autoarchai.itre.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to generate technology recommendations")
public class TechnologyRecommendationRequest {

    @NotBlank
    @Schema(description = "Name of the recommendation process")
    private String recommendationName;

    @Schema(description = "Optional AI observations from HRRE for comparison")
    private List<String> aiObservations;

    @Schema(description = "Optional AI provider to use")
    private String aiProvider;

    @Schema(description = "Optional category filter")
    private String categoryFilter;
}
