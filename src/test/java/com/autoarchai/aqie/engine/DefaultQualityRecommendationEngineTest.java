package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.dto.QualityDimensionScoreDto;
import com.autoarchai.aqie.dto.QualityRecommendationDto;
import com.autoarchai.aqie.dto.TechnicalDebtItemDto;
import com.autoarchai.aqie.entity.DebtCategory;
import com.autoarchai.aqie.entity.DebtSeverity;
import com.autoarchai.aqie.entity.QualityDimension;
import com.autoarchai.aqie.entity.RecommendationPriority;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class DefaultQualityRecommendationEngineTest {

    @InjectMocks
    private DefaultQualityRecommendationEngine recommendationEngine;

    @Test
    void generateRecommendations_withEmptyInputs_returnsEmptyList() {
        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(), List.of());

        assertThat(recommendations).isEmpty();
    }

    @Test
    void generateRecommendations_withLowScoreGeneratesCriticalRecommendation() {
        QualityDimensionScoreDto lowScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.SECURITY)
                .rawScore(25.0)
                .weightedScore(25.0)
                .weight(1.0)
                .evidence("Security score low")
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(lowScore), List.of());

        assertThat(recommendations).isNotEmpty();
        QualityRecommendationDto secRec = recommendations.stream()
                .filter(r -> r.title().contains("Security"))
                .findFirst().orElse(null);
        assertThat(secRec).isNotNull();
        assertThat(secRec.priority()).isEqualTo(RecommendationPriority.CRITICAL);
    }

    @Test
    void generateRecommendations_withMediumScoreGeneratesHighPriorityRecommendation() {
        QualityDimensionScoreDto mediumScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.RELIABILITY)
                .rawScore(50.0)
                .weightedScore(50.0)
                .weight(1.0)
                .evidence("Reliability score average")
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(mediumScore), List.of());

        assertThat(recommendations).isNotEmpty();
        QualityRecommendationDto relRec = recommendations.stream()
                .filter(r -> r.title().contains("Reliability"))
                .findFirst().orElse(null);
        assertThat(relRec).isNotNull();
        assertThat(relRec.priority()).isEqualTo(RecommendationPriority.HIGH);
    }

    @Test
    void generateRecommendations_withHighCriticalDebt_generatesDebtRecommendation() {
        TechnicalDebtItemDto criticalDebt = TechnicalDebtItemDto.builder()
                .debtCategory(DebtCategory.ARCHITECTURE)
                .title("Critical architecture issue")
                .severity(DebtSeverity.CRITICAL)
                .impact(9.0)
                .estimatedEffortHours(40.0)
                .priority(RecommendationPriority.CRITICAL)
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(), List.of(criticalDebt));

        assertThat(recommendations).isNotEmpty();
        QualityRecommendationDto debtRec = recommendations.stream()
                .filter(r -> r.title().contains("critical technical debt"))
                .findFirst().orElse(null);
        assertThat(debtRec).isNotNull();
        assertThat(debtRec.priority()).isEqualTo(RecommendationPriority.CRITICAL);
        assertThat(debtRec.expectedImprovement()).isEqualTo(5.0);
    }

    @Test
    void generateRecommendations_withHighPriorityDebt_generatesHighPriorityRecommendation() {
        TechnicalDebtItemDto highDebt = TechnicalDebtItemDto.builder()
                .debtCategory(DebtCategory.CODE)
                .title("Code quality issue")
                .severity(DebtSeverity.HIGH)
                .impact(7.0)
                .estimatedEffortHours(20.0)
                .priority(RecommendationPriority.HIGH)
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(), List.of(highDebt));

        QualityRecommendationDto highDebtRec = recommendations.stream()
                .filter(r -> r.title().contains("high-priority technical debt"))
                .findFirst().orElse(null);
        assertThat(highDebtRec).isNotNull();
        assertThat(highDebtRec.priority()).isEqualTo(RecommendationPriority.HIGH);
        assertThat(highDebtRec.expectedImprovement()).isEqualTo(3.0);
    }

    @Test
    void generateRecommendations_withSecurityDebt_generatesSecurityRecommendation() {
        TechnicalDebtItemDto securityDebt = TechnicalDebtItemDto.builder()
                .debtCategory(DebtCategory.SECURITY)
                .title("Security vulnerability")
                .severity(DebtSeverity.CRITICAL)
                .impact(9.0)
                .priority(RecommendationPriority.CRITICAL)
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(), List.of(securityDebt));

        QualityRecommendationDto secRec = recommendations.stream()
                .filter(r -> r.title().contains("security-related"))
                .findFirst().orElse(null);
        assertThat(secRec).isNotNull();
        assertThat(secRec.priority()).isEqualTo(RecommendationPriority.CRITICAL);
        assertThat(secRec.affectedDimensions()).contains(QualityDimension.SECURITY);
    }

    @Test
    void generateRecommendations_withLowCouplingAndCohesion_generatesCouplingRecommendation() {
        QualityDimensionScoreDto lowCoupling = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.COUPLING)
                .rawScore(35.0)
                .weightedScore(35.0)
                .weight(1.0)
                .evidence("High coupling detected")
                .build();

        QualityDimensionScoreDto lowCohesion = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.COHESION)
                .rawScore(30.0)
                .weightedScore(30.0)
                .weight(1.0)
                .evidence("Low cohesion detected")
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(lowCoupling, lowCohesion), List.of());

        QualityRecommendationDto couplingRec = recommendations.stream()
                .filter(r -> r.title().contains("coupling and improve cohesion"))
                .findFirst().orElse(null);
        assertThat(couplingRec).isNotNull();
        assertThat(couplingRec.priority()).isEqualTo(RecommendationPriority.HIGH);
        assertThat(couplingRec.affectedDimensions()).contains(QualityDimension.COUPLING);
        assertThat(couplingRec.affectedDimensions()).contains(QualityDimension.COHESION);
    }

    @Test
    void generateRecommendations_withHighCouplingButHighCohesion_noCouplingRecommendation() {
        QualityDimensionScoreDto highCoupling = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.COUPLING)
                .rawScore(35.0)
                .weightedScore(35.0)
                .weight(1.0)
                .evidence("High coupling")
                .build();

        QualityDimensionScoreDto highCohesion = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.COHESION)
                .rawScore(75.0)
                .weightedScore(75.0)
                .weight(1.0)
                .evidence("Good cohesion")
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(highCoupling, highCohesion), List.of());

        QualityRecommendationDto couplingRec = recommendations.stream()
                .filter(r -> r.title().contains("coupling and improve cohesion"))
                .findFirst().orElse(null);
        assertThat(couplingRec).isNull();
    }

    @Test
    void generateRecommendations_withLowTestability_generatesTestabilityRecommendation() {
        QualityDimensionScoreDto lowTestability = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.TESTABILITY)
                .rawScore(20.0)
                .weightedScore(20.0)
                .weight(1.0)
                .evidence("Hard to test")
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(lowTestability), List.of());

        QualityRecommendationDto testRec = recommendations.stream()
                .filter(r -> r.title().contains("Improve testability"))
                .findFirst().orElse(null);
        assertThat(testRec).isNotNull();
        assertThat(testRec.priority()).isEqualTo(RecommendationPriority.HIGH);
        assertThat(testRec.affectedDimensions()).contains(QualityDimension.TESTABILITY);
    }

    @Test
    void generateRecommendations_withTestabilityAboveThreshold_noTestabilityRecommendation() {
        QualityDimensionScoreDto highTestability = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.TESTABILITY)
                .rawScore(65.0)
                .weightedScore(65.0)
                .weight(1.0)
                .evidence("Good testability")
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(highTestability), List.of());

        QualityRecommendationDto testRec = recommendations.stream()
                .filter(r -> r.title().contains("Improve testability"))
                .findFirst().orElse(null);
        assertThat(testRec).isNull();
    }

    @Test
    void generateRecommendations_withNullScoreRawScore_skipsDimension() {
        QualityDimensionScoreDto nullScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.SECURITY)
                .rawScore(null)
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(nullScore), List.of());

        assertThat(recommendations).isEmpty();
    }

    @Test
    void generateRecommendations_withNullDimension_skipsDimension() {
        QualityDimensionScoreDto nullDim = QualityDimensionScoreDto.builder()
                .dimension(null)
                .rawScore(30.0)
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(nullDim), List.of());

        assertThat(recommendations).isEmpty();
    }

    @Test
    void generateRecommendations_multipleLowScores_generatesMultipleRecommendations() {
        QualityDimensionScoreDto lowSec = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.SECURITY)
                .rawScore(20.0).weightedScore(20.0).weight(1.0).evidence("Low").build();
        QualityDimensionScoreDto lowPerf = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.PERFORMANCE_READINESS)
                .rawScore(30.0).weightedScore(30.0).weight(1.0).evidence("Low").build();
        QualityDimensionScoreDto lowTest = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.TESTABILITY)
                .rawScore(25.0).weightedScore(25.0).weight(1.0).evidence("Low").build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(lowSec, lowPerf, lowTest), List.of());

        assertThat(recommendations.size()).isGreaterThanOrEqualTo(3);
    }

    @Test
    void generateRecommendations_expectedImprovementIsCapped() {
        QualityDimensionScoreDto veryLowScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.SECURITY)
                .rawScore(5.0)
                .weightedScore(5.0)
                .weight(1.0)
                .evidence("Very low")
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(veryLowScore), List.of());

        QualityRecommendationDto rec = recommendations.stream()
                .filter(r -> r.title().contains("Security"))
                .findFirst().orElseThrow();
        assertThat(rec.expectedImprovement()).isLessThanOrEqualTo(30.0);
    }

    @Test
    void generateRecommendations_withLowScore_reasonContainsThresholdInfo() {
        QualityDimensionScoreDto lowScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.MODULARITY)
                .rawScore(35.0)
                .weightedScore(35.0)
                .weight(1.0)
                .evidence("Low modularity")
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(lowScore), List.of());

        QualityRecommendationDto rec = recommendations.stream()
                .filter(r -> r.title().contains("Modularity"))
                .findFirst().orElseThrow();
        assertThat(rec.reason()).contains("40.0");
    }

    @Test
    void generateRecommendations_withMediumScore_reasonContainsThresholdInfo() {
        QualityDimensionScoreDto mediumScore = QualityDimensionScoreDto.builder()
                .dimension(QualityDimension.AVAILABILITY)
                .rawScore(50.0)
                .weightedScore(50.0)
                .weight(1.0)
                .evidence("Average availability")
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(mediumScore), List.of());

        QualityRecommendationDto rec = recommendations.stream()
                .filter(r -> r.title().contains("Availability"))
                .findFirst().orElseThrow();
        assertThat(rec.reason()).contains("60.0");
    }

    @Test
    void generateRecommendations_debtRecommendationIncludesEvidence() {
        TechnicalDebtItemDto debt = TechnicalDebtItemDto.builder()
                .debtCategory(DebtCategory.ARCHITECTURE)
                .title("Circular dependency")
                .severity(DebtSeverity.CRITICAL)
                .estimatedEffortHours(40.0)
                .priority(RecommendationPriority.CRITICAL)
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(), List.of(debt));

        QualityRecommendationDto rec = recommendations.stream()
                .filter(r -> r.title().contains("critical technical debt"))
                .findFirst().orElseThrow();
        assertThat(rec.supportingEvidence()).contains("Circular dependency");
    }

    @Test
    void generateRecommendations_withMultipleCriticalDebtItems_totalsEffort() {
        TechnicalDebtItemDto debt1 = TechnicalDebtItemDto.builder()
                .debtCategory(DebtCategory.ARCHITECTURE)
                .title("Issue 1")
                .severity(DebtSeverity.CRITICAL)
                .estimatedEffortHours(20.0)
                .priority(RecommendationPriority.CRITICAL)
                .build();
        TechnicalDebtItemDto debt2 = TechnicalDebtItemDto.builder()
                .debtCategory(DebtCategory.CODE)
                .title("Issue 2")
                .severity(DebtSeverity.CRITICAL)
                .estimatedEffortHours(30.0)
                .priority(RecommendationPriority.CRITICAL)
                .build();

        List<QualityRecommendationDto> recommendations =
                recommendationEngine.generateRecommendations(List.of(), List.of(debt1, debt2));

        QualityRecommendationDto rec = recommendations.stream()
                .filter(r -> r.title().contains("critical technical debt"))
                .findFirst().orElseThrow();
        assertThat(rec.description()).contains("50.0");
    }
}
