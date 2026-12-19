package com.autoarchai.aqie.entity;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Quality dimensions evaluated by AQIE")
public enum QualityDimension {

    MAINTAINABILITY("Ability to modify, extend, and understand the architecture", 1.0),
    SCALABILITY("Ability to handle increasing load and growth", 1.0),
    RELIABILITY("Consistency and dependability of the architecture", 1.0),
    SECURITY("Protection against threats and vulnerabilities", 1.0),
    PERFORMANCE_READINESS("Architecture suitability for performance requirements", 1.0),
    AVAILABILITY("Uptime and fault tolerance capabilities", 1.0),
    MODULARITY("Degree of component independence and encapsulation", 1.0),
    COUPLING("Degree of interdependency between components", 1.0),
    COHESION("Degree of focus and responsibility within components", 1.0),
    COMPLEXITY("Structural and cognitive complexity of the architecture", 1.0),
    TECHNICAL_DEBT("Accumulated cost of shortcuts and suboptimal decisions", 1.0),
    DEPLOYMENT_READINESS("Suitability for deployment and operations", 1.0),
    EXTENSIBILITY("Ease of adding new features and capabilities", 1.0),
    TESTABILITY("Ease of testing the architecture effectively", 1.0);

    private final String description;
    private final double defaultWeight;

    QualityDimension(String description, double defaultWeight) {
        this.description = description;
        this.defaultWeight = defaultWeight;
    }

    public String getDescription() {
        return description;
    }

    public double getDefaultWeight() {
        return defaultWeight;
    }
}
