package com.autoarchai.decision.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleDefinition {
    private String ruleId;
    private String ruleGroup;
    private int priority;
    private String condition;
    private String recommendation;
    private String rationale;
    private boolean enabled;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RuleFile {
        private List<RuleDefinition> rules;
    }
}
