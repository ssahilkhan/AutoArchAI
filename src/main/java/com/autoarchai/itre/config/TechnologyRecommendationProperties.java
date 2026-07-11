package com.autoarchai.itre.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.itre")
public class TechnologyRecommendationProperties {

    private ConfidenceWeights confidenceWeights = new ConfidenceWeights();
    private PriorityThresholds priorityThresholds = new PriorityThresholds();
    private ConsistencyBonuses consistencyBonuses = new ConsistencyBonuses();

    @Data
    public static class ConfidenceWeights {
        private double ruleMatch = 0.35;
        private double architectureConsistency = 0.20;
        private double requirementConfidence = 0.15;
        private double decisionConfidence = 0.20;
        private double aiAgreement = 0.10;
    }

    @Data
    public static class PriorityThresholds {
        private int critical = 90;
        private int high = 75;
        private int medium = 50;
    }

    @Data
    public static class ConsistencyBonuses {
        private double base = 0.5;
        private double microservicesMatch = 0.3;
        private double messagingMatch = 0.3;
        private double cachingMatch = 0.2;
    }
}
