package com.autoarchai.aqie.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "app.aqie")
public class QualityEngineProperties {

    private double defaultWeight = 1.0;
    private double minConfidence = 0.0;
    private double maxConfidence = 1.0;
    private boolean aiExplanationsEnabled = false;

    private Map<String, Double> dimensionWeights = new HashMap<>();

    private DebtEstimation debtEstimation = new DebtEstimation();

    @Data
    public static class DebtEstimation {
        private double criticalImpactThreshold = 8.0;
        private double highImpactThreshold = 6.0;
        private double mediumImpactThreshold = 4.0;
        private double baseEffortHoursCritical = 40.0;
        private double baseEffortHoursHigh = 20.0;
        private double baseEffortHoursMedium = 8.0;
        private double baseEffortHoursLow = 2.0;
    }
}
