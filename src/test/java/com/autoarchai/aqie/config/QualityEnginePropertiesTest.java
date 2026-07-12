package com.autoarchai.aqie.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class QualityEnginePropertiesTest {

    private QualityEngineProperties properties;

    @BeforeEach
    void setUp() {
        properties = new QualityEngineProperties();
    }

    @Test
    void defaultWeight_isOne() {
        assertThat(properties.getDefaultWeight()).isEqualTo(1.0);
    }

    @Test
    void minConfidence_isZero() {
        assertThat(properties.getMinConfidence()).isEqualTo(0.0);
    }

    @Test
    void maxConfidence_isOne() {
        assertThat(properties.getMaxConfidence()).isEqualTo(1.0);
    }

    @Test
    void aiExplanationsEnabled_isFalse() {
        assertThat(properties.isAiExplanationsEnabled()).isFalse();
    }

    @Test
    void dimensionWeights_defaultIsEmptyMap() {
        assertThat(properties.getDimensionWeights()).isNotNull().isEmpty();
    }

    @Test
    void dimensionWeights_canBeSet() {
        properties.getDimensionWeights().put("SECURITY", 1.5);
        properties.getDimensionWeights().put("MAINTAINABILITY", 1.2);

        assertThat(properties.getDimensionWeights()).hasSize(2);
        assertThat(properties.getDimensionWeights()).containsEntry("SECURITY", 1.5);
        assertThat(properties.getDimensionWeights()).containsEntry("MAINTAINABILITY", 1.2);
    }

    @Test
    void debtEstimation_hasDefaults() {
        QualityEngineProperties.DebtEstimation est = properties.getDebtEstimation();

        assertThat(est).isNotNull();
        assertThat(est.getCriticalImpactThreshold()).isEqualTo(8.0);
        assertThat(est.getHighImpactThreshold()).isEqualTo(6.0);
        assertThat(est.getMediumImpactThreshold()).isEqualTo(4.0);
        assertThat(est.getBaseEffortHoursCritical()).isEqualTo(40.0);
        assertThat(est.getBaseEffortHoursHigh()).isEqualTo(20.0);
        assertThat(est.getBaseEffortHoursMedium()).isEqualTo(8.0);
        assertThat(est.getBaseEffortHoursLow()).isEqualTo(2.0);
    }

    @Test
    void debtEstimation_canBeCustomized() {
        QualityEngineProperties.DebtEstimation est = properties.getDebtEstimation();
        est.setBaseEffortHoursCritical(60.0);
        est.setCriticalImpactThreshold(9.0);

        assertThat(est.getBaseEffortHoursCritical()).isEqualTo(60.0);
        assertThat(est.getCriticalImpactThreshold()).isEqualTo(9.0);
    }

    @Test
    void setters_work() {
        properties.setDefaultWeight(2.0);
        properties.setMinConfidence(0.1);
        properties.setMaxConfidence(0.9);
        properties.setAiExplanationsEnabled(true);

        assertThat(properties.getDefaultWeight()).isEqualTo(2.0);
        assertThat(properties.getMinConfidence()).isEqualTo(0.1);
        assertThat(properties.getMaxConfidence()).isEqualTo(0.9);
        assertThat(properties.isAiExplanationsEnabled()).isTrue();
    }
}
