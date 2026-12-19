package com.autoarchai.aqie.dto;

import com.autoarchai.aqie.entity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class QualityDtoTest {

    @Test
    void qualityEvaluationDto_builder_createsDto() {
        UUID id = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        QualityEvaluationDto dto = QualityEvaluationDto.builder()
                .id(id)
                .projectId(projectId)
                .evaluationStatus(EvaluationStatus.COMPLETED)
                .overallQualityScore(72.5)
                .totalDimensionsEvaluated(14)
                .totalRecommendations(5)
                .totalDebtItems(3)
                .executionTimeMs(1500L)
                .dimensionScores(List.of())
                .debtItems(List.of())
                .recommendations(List.of())
                .scoresByDimension(Map.of(QualityDimension.SECURITY, 72.5))
                .createdAt(LocalDateTime.now())
                .build();

        assertThat(dto.id()).isEqualTo(id);
        assertThat(dto.projectId()).isEqualTo(projectId);
        assertThat(dto.evaluationStatus()).isEqualTo(EvaluationStatus.COMPLETED);
        assertThat(dto.overallQualityScore()).isEqualTo(72.5);
        assertThat(dto.totalDimensionsEvaluated()).isEqualTo(14);
        assertThat(dto.totalRecommendations()).isEqualTo(5);
        assertThat(dto.totalDebtItems()).isEqualTo(3);
        assertThat(dto.executionTimeMs()).isEqualTo(1500L);
        assertThat(dto.dimensionScores()).isEmpty();
        assertThat(dto.debtItems()).isEmpty();
        assertThat(dto.recommendations()).isEmpty();
        assertThat(dto.scoresByDimension()).containsEntry(QualityDimension.SECURITY, 72.5);
    }

    @Test
    void qualityDimensionScoreDto_builder_createsDto() {
        QualityDimensionScoreDto dto = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.MAINTAINABILITY)
                .rawScore(80.0)
                .weightedScore(80.0)
                .weight(1.2)
                .evidence("Compliance score: 75")
                .ruleReferences("SOLID-001")
                .validationReferences("ComplianceScore:MAINTAINABILITY")
                .technologyReferences("")
                .architectureReferences("Element count: 15")
                .confidence(0.9)
                .build();

        assertThat(dto.dimension()).isEqualTo(QualityDimension.MAINTAINABILITY);
        assertThat(dto.rawScore()).isEqualTo(80.0);
        assertThat(dto.weightedScore()).isEqualTo(80.0);
        assertThat(dto.weight()).isEqualTo(1.2);
        assertThat(dto.evidence()).isEqualTo("Compliance score: 75");
        assertThat(dto.confidence()).isEqualTo(0.9);
    }

    @Test
    void technicalDebtItemDto_builder_createsDto() {
        TechnicalDebtItemDto dto = TechnicalDebtItemDto.builder()
                .debtCategory(DebtCategory.ARCHITECTURE)
                .title("God component detected")
                .description("ServiceA has too many responsibilities")
                .severity(DebtSeverity.HIGH)
                .impact(7.0)
                .estimatedEffortHours(20.0)
                .priority(RecommendationPriority.HIGH)
                .affectedComponents(List.of("ServiceA"))
                .evidence("Smell: GOD_COMPONENT")
                .recommendation("Split into smaller services")
                .build();

        assertThat(dto.debtCategory()).isEqualTo(DebtCategory.ARCHITECTURE);
        assertThat(dto.title()).isEqualTo("God component detected");
        assertThat(dto.severity()).isEqualTo(DebtSeverity.HIGH);
        assertThat(dto.impact()).isEqualTo(7.0);
        assertThat(dto.estimatedEffortHours()).isEqualTo(20.0);
        assertThat(dto.affectedComponents()).containsExactly("ServiceA");
    }

    @Test
    void qualityRecommendationDto_builder_createsDto() {
        QualityRecommendationDto dto = QualityRecommendationDto.builder()
                .title("Improve testability")
                .description("Add interfaces for testable seams")
                .reason("Testability score is below 40")
                .expectedImprovement(20.0)
                .affectedDimensions(List.of(QualityDimension.TESTABILITY, QualityDimension.MODULARITY))
                .priority(RecommendationPriority.HIGH)
                .supportingEvidence("Interfaces: 1; God components: 3")
                .affectedComponents(List.of("ServiceA"))
                .build();

        assertThat(dto.title()).isEqualTo("Improve testability");
        assertThat(dto.expectedImprovement()).isEqualTo(20.0);
        assertThat(dto.affectedDimensions()).hasSize(2);
        assertThat(dto.priority()).isEqualTo(RecommendationPriority.HIGH);
    }

    @Test
    void qualityMetricsDto_builder_createsDto() {
        QualityMetricsDto dto = QualityMetricsDto.builder()
                .totalEvaluations(10L)
                .totalExecutionTimeMs(15000L)
                .averageExecutionTimeMs(1500.0)
                .totalDimensionsEvaluated(140L)
                .totalRecommendationsGenerated(50L)
                .totalDebtItemsFound(30L)
                .averageQualityScore(72.5)
                .evaluationsByStatus(Map.of(
                        EvaluationStatus.COMPLETED, 8L,
                        EvaluationStatus.FAILED, 2L
                ))
                .build();

        assertThat(dto.totalEvaluations()).isEqualTo(10L);
        assertThat(dto.averageExecutionTimeMs()).isEqualTo(1500.0);
        assertThat(dto.averageQualityScore()).isEqualTo(72.5);
        assertThat(dto.evaluationsByStatus()).hasSize(2);
        assertThat(dto.evaluationsByStatus()).containsEntry(EvaluationStatus.COMPLETED, 8L);
    }

    @Test
    void qualityEvaluationDto_withNullFields() {
        QualityEvaluationDto dto = QualityEvaluationDto.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .build();

        assertThat(dto.evaluationStatus()).isNull();
        assertThat(dto.overallQualityScore()).isNull();
        assertThat(dto.dimensionScores()).isNull();
        assertThat(dto.debtItems()).isNull();
        assertThat(dto.recommendations()).isNull();
    }

    @Test
    void qualityDimensionScoreDto_withNullFields() {
        QualityDimensionScoreDto dto = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.COMPLEXITY)
                .rawScore(65.0)
                .build();

        assertThat(dto.weightedScore()).isNull();
        assertThat(dto.weight()).isNull();
        assertThat(dto.evidence()).isNull();
        assertThat(dto.confidence()).isNull();
    }
}
