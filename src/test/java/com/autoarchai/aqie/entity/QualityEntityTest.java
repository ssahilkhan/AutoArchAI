package com.autoarchai.aqie.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class QualityEntityTest {

    @Test
    void qualityEvaluation_builder_createsEntity() {
        UUID projectId = UUID.randomUUID();
        QualityEvaluation evaluation = QualityEvaluation.builder()
                .projectId(projectId)
                .validationReportId(UUID.randomUUID())
                .architectureModelId(UUID.randomUUID())
                .evaluationStatus(EvaluationStatus.RUNNING)
                .overallQualityScore(75.0)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(5)
                .totalDebtItems(3)
                .executionTimeMs(1500L)
                .build();

        assertThat(evaluation.getProjectId()).isEqualTo(projectId);
        assertThat(evaluation.getEvaluationStatus()).isEqualTo(EvaluationStatus.RUNNING);
        assertThat(evaluation.getOverallQualityScore()).isEqualTo(75.0);
        assertThat(evaluation.getTotalDimensionsEvaluated()).isEqualTo(14);
        assertThat(evaluation.getTotalRecommendations()).isEqualTo(5);
        assertThat(evaluation.getTotalDebtItems()).isEqualTo(3);
        assertThat(evaluation.getExecutionTimeMs()).isEqualTo(1500L);
    }

    @Test
    void qualityEvaluation_defaults_appliedByBuilder() {
        QualityEvaluation evaluation = QualityEvaluation.builder()
                .projectId(UUID.randomUUID())
                .build();

        assertThat(evaluation.getEvaluationStatus()).isEqualTo(EvaluationStatus.RUNNING);
        assertThat(evaluation.getOverallQualityScore()).isEqualTo(0.0);
        assertThat(evaluation.getTotalDimensionsEvaluated()).isEqualTo(0);
        assertThat(evaluation.getTotalRecommendations()).isEqualTo(0);
        assertThat(evaluation.getTotalDebtItems()).isEqualTo(0);
        assertThat(evaluation.getExecutionTimeMs()).isEqualTo(0L);
    }

    @Test
    void qualityEvaluation_noArgsConstructor_createsEmptyEntity() {
        QualityEvaluation evaluation = new QualityEvaluation();
        assertThat(evaluation).isNotNull();
        assertThat(evaluation.getId()).isNull();
        assertThat(evaluation.getProjectId()).isNull();
    }

    @Test
    void qualityEvaluation_setters_work() {
        QualityEvaluation evaluation = new QualityEvaluation();
        UUID projectId = UUID.randomUUID();
        evaluation.setProjectId(projectId);
        evaluation.setEvaluationStatus(EvaluationStatus.COMPLETED);
        evaluation.setOverallQualityScore(85.5);
        evaluation.setErrorMessage("test error");

        assertThat(evaluation.getProjectId()).isEqualTo(projectId);
        assertThat(evaluation.getEvaluationStatus()).isEqualTo(EvaluationStatus.COMPLETED);
        assertThat(evaluation.getOverallQualityScore()).isEqualTo(85.5);
        assertThat(evaluation.getErrorMessage()).isEqualTo("test error");
    }

    @Test
    void qualityDimensionScore_builder_createsEntity() {
        QualityDimensionScore score = QualityDimensionScore.builder()
                .evaluationId(UUID.randomUUID())
                .dimension(QualityDimension.SECURITY)
                .rawScore(72.5)
                .weightedScore(72.5)
                .weight(1.0)
                .evidence("Security findings: 2")
                .confidence(0.85)
                .createdAt(LocalDateTime.now())
                .build();

        assertThat(score.getDimension()).isEqualTo(QualityDimension.SECURITY);
        assertThat(score.getRawScore()).isEqualTo(72.5);
        assertThat(score.getWeightedScore()).isEqualTo(72.5);
        assertThat(score.getWeight()).isEqualTo(1.0);
        assertThat(score.getEvidence()).isEqualTo("Security findings: 2");
        assertThat(score.getConfidence()).isEqualTo(0.85);
    }

    @Test
    void qualityDebtItem_builder_createsEntity() {
        QualityDebtItem debtItem = QualityDebtItem.builder()
                .evaluationId(UUID.randomUUID())
                .debtCategory(DebtCategory.SECURITY)
                .title("Missing encryption")
                .description("Data not encrypted at rest")
                .severity(DebtSeverity.HIGH)
                .impact(7.0)
                .estimatedEffortHours(20.0)
                .priority(RecommendationPriority.HIGH)
                .affectedComponents("DataService")
                .evidence("Security risk score: 7.5")
                .recommendation("Implement AES-256 encryption")
                .build();

        assertThat(debtItem.getDebtCategory()).isEqualTo(DebtCategory.SECURITY);
        assertThat(debtItem.getTitle()).isEqualTo("Missing encryption");
        assertThat(debtItem.getSeverity()).isEqualTo(DebtSeverity.HIGH);
        assertThat(debtItem.getImpact()).isEqualTo(7.0);
        assertThat(debtItem.getEstimatedEffortHours()).isEqualTo(20.0);
        assertThat(debtItem.getPriority()).isEqualTo(RecommendationPriority.HIGH);
    }

    @Test
    void qualityRecommendation_builder_createsEntity() {
        QualityRecommendation recommendation = QualityRecommendation.builder()
                .evaluationId(UUID.randomUUID())
                .title("Improve security")
                .description("Add encryption")
                .reason("Security score is low")
                .expectedImprovement(15.0)
                .affectedDimensions("SECURITY,MAINTAINABILITY")
                .priority(RecommendationPriority.CRITICAL)
                .supportingEvidence("Security findings: 5")
                .affectedComponents("DataService")
                .build();

        assertThat(recommendation.getTitle()).isEqualTo("Improve security");
        assertThat(recommendation.getExpectedImprovement()).isEqualTo(15.0);
        assertThat(recommendation.getPriority()).isEqualTo(RecommendationPriority.CRITICAL);
    }

    @Test
    void qualityReport_builder_createsEntity() {
        QualityReport report = QualityReport.builder()
                .evaluationId(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .reportFormat(ReportFormat.JSON)
                .reportContent("{\"test\": true}")
                .build();

        assertThat(report.getReportFormat()).isEqualTo(ReportFormat.JSON);
        assertThat(report.getReportContent()).isEqualTo("{\"test\": true}");
    }

    @Test
    void qualityEvaluation_toString_containsClassName() {
        QualityEvaluation evaluation = QualityEvaluation.builder()
                .projectId(UUID.randomUUID())
                .build();

        assertThat(evaluation.toString()).contains("QualityEvaluation");
    }
}
