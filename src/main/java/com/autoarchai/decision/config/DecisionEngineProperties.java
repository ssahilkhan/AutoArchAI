package com.autoarchai.decision.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.esade")
public class DecisionEngineProperties {

    private PriorityThresholds priorityThresholds = new PriorityThresholds();
    private ConfidenceWeights confidenceWeights = new ConfidenceWeights();
    private ConflictWeights conflictWeights = new ConflictWeights();

    @Data
    public static class PriorityThresholds {
        private int critical = 90;
        private int high = 70;
        private int medium = 40;
    }

    @Data
    public static class ConfidenceWeights {
        private double aiReduction = 0.5;
        private double knowledgeBonus = 0.1;
    }

    @Data
    public static class ConflictWeights {
        private double engineeringRuleWeight = 0.7;
        private double aiWeight = 0.3;
        private double conflictReduction = 0.85;
        private double criticalBase = 0.95;
        private double highBase = 0.85;
        private double mediumBase = 0.70;
        private double lowBase = 0.55;
    }
}
