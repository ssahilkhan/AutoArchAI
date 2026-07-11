package com.autoarchai.avce.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.avce")
public class ValidationEngineProperties {

    private SmellThresholds smellThresholds = new SmellThresholds();
    private RiskWeights riskWeights = new RiskWeights();
    private ValidationLimits validationLimits = new ValidationLimits();
    private ComplianceThresholds complianceThresholds = new ComplianceThresholds();

    @Data
    public static class SmellThresholds {
        private int godComponentPercentage = 50;
        private int highCouplingThreshold = 7;
        private int lowCohesionTypeCount = 3;
        private int excessiveDependenciesMultiplier = 2;
        private int missingInterfaceIncomingCount = 3;
    }

    @Data
    public static class RiskWeights {
        private double performanceWeight = 1.0;
        private double scalabilityWeight = 1.0;
        private double securityWeight = 1.5;
        private double availabilityWeight = 1.2;
        private double maintainabilityWeight = 1.0;
        private double technicalDebtWeight = 0.8;
        private double reliabilityWeight = 1.0;
        private double complianceWeight = 0.9;
    }

    @Data
    public static class ValidationLimits {
        private int maxFindingsPerReport = 1000;
        private int maxElementsAnalyzed = 500;
        private boolean cacheEnabled = true;
        private long cacheTtlMs = 300000;
    }

    @Data
    public static class ComplianceThresholds {
        private double srpTypeDominancePercentage = 40.0;
        private int kissMaxOutgoingDependencies = 7;
        private int socMaxConnectedTypes = 5;
        private int ispMaxIncomingWithoutInterface = 2;
        private double godComponentDependencyPercentage = 50.0;
        private int minCleanArchitectureLayers = 4;
    }
}
