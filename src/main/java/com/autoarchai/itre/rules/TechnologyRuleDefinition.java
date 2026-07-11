package com.autoarchai.itre.rules;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.List;

@Builder
public record TechnologyRuleDefinition(
        @Schema(description = "Unique rule ID") String ruleId,
        @Schema(description = "Rule group/category") String ruleGroup,
        @Schema(description = "Rule priority (higher = more important)") Integer priority,
        @Schema(description = "Condition expression to evaluate") String condition,
        @Schema(description = "Recommended technology ID") String recommendation,
        @Schema(description = "Alternative technology IDs") List<String> alternatives,
        @Schema(description = "Rationale for the recommendation") String rationale,
        @Schema(description = "Whether rule is enabled") Boolean enabled
) {}
