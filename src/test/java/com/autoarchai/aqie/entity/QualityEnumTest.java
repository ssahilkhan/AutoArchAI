package com.autoarchai.aqie.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class QualityEnumTest {

    @Test
    void debtCategory_has6Values() {
        assertThat(DebtCategory.values()).hasSize(6);
    }

    @Test
    void debtCategory_containsAllExpected() {
        assertThat(DebtCategory.values()).containsExactlyInAnyOrder(
                DebtCategory.ARCHITECTURE,
                DebtCategory.CODE,
                DebtCategory.TECHNOLOGY,
                DebtCategory.SECURITY,
                DebtCategory.PERFORMANCE,
                DebtCategory.MAINTAINABILITY
        );
    }

    @Test
    void debtSeverity_has4Values() {
        assertThat(DebtSeverity.values()).hasSize(4);
    }

    @Test
    void debtSeverity_containsAllExpected() {
        assertThat(DebtSeverity.values()).containsExactlyInAnyOrder(
                DebtSeverity.CRITICAL,
                DebtSeverity.HIGH,
                DebtSeverity.MEDIUM,
                DebtSeverity.LOW
        );
    }

    @Test
    void recommendationPriority_has4Values() {
        assertThat(RecommendationPriority.values()).hasSize(4);
    }

    @Test
    void recommendationPriority_containsAllExpected() {
        assertThat(RecommendationPriority.values()).containsExactlyInAnyOrder(
                RecommendationPriority.CRITICAL,
                RecommendationPriority.HIGH,
                RecommendationPriority.MEDIUM,
                RecommendationPriority.LOW
        );
    }

    @Test
    void reportFormat_has4Values() {
        assertThat(ReportFormat.values()).hasSize(4);
    }

    @Test
    void reportFormat_containsAllExpected() {
        assertThat(ReportFormat.values()).containsExactlyInAnyOrder(
                ReportFormat.JSON,
                ReportFormat.YAML,
                ReportFormat.MARKDOWN,
                ReportFormat.HTML
        );
    }

    @Test
    void evaluationStatus_has3Values() {
        assertThat(EvaluationStatus.values()).hasSize(3);
    }

    @Test
    void evaluationStatus_containsAllExpected() {
        assertThat(EvaluationStatus.values()).containsExactlyInAnyOrder(
                EvaluationStatus.RUNNING,
                EvaluationStatus.COMPLETED,
                EvaluationStatus.FAILED
        );
    }

    @Test
    void evaluationStatus_valueOf_validNames() {
        assertThat(EvaluationStatus.valueOf("RUNNING")).isEqualTo(EvaluationStatus.RUNNING);
        assertThat(EvaluationStatus.valueOf("COMPLETED")).isEqualTo(EvaluationStatus.COMPLETED);
        assertThat(EvaluationStatus.valueOf("FAILED")).isEqualTo(EvaluationStatus.FAILED);
    }

    @Test
    void debtCategory_valueOf_validNames() {
        assertThat(DebtCategory.valueOf("ARCHITECTURE")).isEqualTo(DebtCategory.ARCHITECTURE);
        assertThat(DebtCategory.valueOf("SECURITY")).isEqualTo(DebtCategory.SECURITY);
    }

    @Test
    void debtSeverity_valueOf_validNames() {
        assertThat(DebtSeverity.valueOf("CRITICAL")).isEqualTo(DebtSeverity.CRITICAL);
        assertThat(DebtSeverity.valueOf("LOW")).isEqualTo(DebtSeverity.LOW);
    }

    @Test
    void reportFormat_valueOf_validNames() {
        assertThat(ReportFormat.valueOf("JSON")).isEqualTo(ReportFormat.JSON);
        assertThat(ReportFormat.valueOf("HTML")).isEqualTo(ReportFormat.HTML);
    }
}
