package com.autoarchai.aqie.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class QualityDimensionTest {

    @Test
    void has14Dimensions() {
        assertThat(QualityDimension.values()).hasSize(14);
    }

    @Test
    void allDimensionsHaveDescription() {
        for (QualityDimension dimension : QualityDimension.values()) {
            assertThat(dimension.getDescription()).isNotBlank();
        }
    }

    @Test
    void allDimensionsHaveDefaultWeightOfOne() {
        for (QualityDimension dimension : QualityDimension.values()) {
            assertThat(dimension.getDefaultWeight()).isEqualTo(1.0);
        }
    }

    @Test
    void maintainability_hasCorrectDescription() {
        assertThat(QualityDimension.MAINTAINABILITY.getDescription())
                .contains("modify");
    }

    @Test
    void scalability_hasCorrectDescription() {
        assertThat(QualityDimension.SCALABILITY.getDescription())
                .contains("load");
    }

    @Test
    void reliability_hasCorrectDescription() {
        assertThat(QualityDimension.RELIABILITY.getDescription())
                .contains("dependability");
    }

    @Test
    void security_hasCorrectDescription() {
        assertThat(QualityDimension.SECURITY.getDescription())
                .contains("threats");
    }

    @Test
    void valueOf_validName_returnsEnum() {
        assertThat(QualityDimension.valueOf("MAINTAINABILITY"))
                .isEqualTo(QualityDimension.MAINTAINABILITY);
    }

    @Test
    void values_containsAllExpectedDimensions() {
        assertThat(QualityDimension.values()).containsExactlyInAnyOrder(
                QualityDimension.MAINTAINABILITY,
                QualityDimension.SCALABILITY,
                QualityDimension.RELIABILITY,
                QualityDimension.SECURITY,
                QualityDimension.PERFORMANCE_READINESS,
                QualityDimension.AVAILABILITY,
                QualityDimension.MODULARITY,
                QualityDimension.COUPLING,
                QualityDimension.COHESION,
                QualityDimension.COMPLEXITY,
                QualityDimension.TECHNICAL_DEBT,
                QualityDimension.DEPLOYMENT_READINESS,
                QualityDimension.EXTENSIBILITY,
                QualityDimension.TESTABILITY
        );
    }
}
