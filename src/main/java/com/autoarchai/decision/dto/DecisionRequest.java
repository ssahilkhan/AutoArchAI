package com.autoarchai.decision.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to generate architecture decisions")
public class DecisionRequest {

    @NotBlank
    @Schema(description = "Name of the decision process")
    private String decisionName;

    @Schema(description = "Requirements to evaluate")
    private List<RequirementInput> requirements;

    @Schema(description = "Business rules to consider")
    private List<String> businessRules;

    @Schema(description = "Existing AI observations to incorporate")
    private List<String> aiObservations;

    @Schema(description = "Additional context key-value pairs")
    private Map<String, String> context;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "A single requirement input for decision making")
    public static class RequirementInput {
        @NotBlank
        private String id;
        private String title;
        private String description;
        private String priority;
        private String type;
        private Double confidence;
    }
}
