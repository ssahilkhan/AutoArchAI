package com.autoarchai.aqie.engine;

import com.autoarchai.aqie.dto.QualityDimensionScoreDto;
import com.autoarchai.aqie.dto.QualityRecommendationDto;
import com.autoarchai.aqie.dto.TechnicalDebtItemDto;
import com.autoarchai.aqie.entity.DebtSeverity;
import com.autoarchai.aqie.entity.QualityDimension;
import com.autoarchai.aqie.entity.RecommendationPriority;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class DefaultQualityRecommendationEngine implements QualityRecommendationEngine {

    private static final double LOW_SCORE_THRESHOLD = 40.0;
    private static final double MEDIUM_SCORE_THRESHOLD = 60.0;
    private static final double HIGH_IMPROVEMENT_THRESHOLD = 10.0;

    @Override
    public List<QualityRecommendationDto> generateRecommendations(
            List<QualityDimensionScoreDto> dimensionScores,
            List<TechnicalDebtItemDto> debtItems) {

        log.info("Generating recommendations for {} dimensions, {} debt items",
                dimensionScores.size(), debtItems.size());

        List<QualityRecommendationDto> recommendations = new ArrayList<>();

        recommendations.addAll(generateDimensionRecommendations(dimensionScores));
        recommendations.addAll(generateDebtRecommendations(debtItems));
        recommendations.addAll(generateCouplingRecommendations(dimensionScores));
        recommendations.addAll(generateTestabilityRecommendations(dimensionScores));

        return recommendations;
    }

    private List<QualityRecommendationDto> generateDimensionRecommendations(List<QualityDimensionScoreDto> scores) {
        List<QualityRecommendationDto> recommendations = new ArrayList<>();

        for (QualityDimensionScoreDto score : scores) {
            if (score.rawScore() == null || score.dimension() == null) continue;

            if (score.rawScore() < LOW_SCORE_THRESHOLD) {
                double expectedImprovement = Math.min(100.0 - score.rawScore(), 30.0);
                recommendations.add(QualityRecommendationDto.builder()
                        .title("Improve " + formatDimension(score.dimension()))
                        .description("The " + formatDimension(score.dimension()) + " score is critically low at " +
                                String.format("%.1f", score.rawScore()) + "/100. Significant improvement is needed.")
                        .reason("Score below " + LOW_SCORE_THRESHOLD + " threshold indicates major quality concerns in this dimension.")
                        .expectedImprovement(expectedImprovement)
                        .affectedDimensions(List.of(score.dimension()))
                        .priority(RecommendationPriority.CRITICAL)
                        .supportingEvidence(score.evidence())
                        .build());
            } else if (score.rawScore() < MEDIUM_SCORE_THRESHOLD) {
                double expectedImprovement = Math.min(MEDIUM_SCORE_THRESHOLD - score.rawScore(), 15.0);
                recommendations.add(QualityRecommendationDto.builder()
                        .title("Enhance " + formatDimension(score.dimension()))
                        .description("The " + formatDimension(score.dimension()) + " score is below average at " +
                                String.format("%.1f", score.rawScore()) + "/100. Improvement recommended.")
                        .reason("Score below " + MEDIUM_SCORE_THRESHOLD + " threshold indicates room for improvement.")
                        .expectedImprovement(expectedImprovement)
                        .affectedDimensions(List.of(score.dimension()))
                        .priority(RecommendationPriority.HIGH)
                        .supportingEvidence(score.evidence())
                        .build());
            }
        }

        return recommendations;
    }

    private List<QualityRecommendationDto> generateDebtRecommendations(List<TechnicalDebtItemDto> debtItems) {
        List<QualityRecommendationDto> recommendations = new ArrayList<>();

        long criticalDebt = debtItems.stream()
                .filter(d -> d.severity() == DebtSeverity.CRITICAL).count();
        long highDebt = debtItems.stream()
                .filter(d -> d.severity() == DebtSeverity.HIGH).count();

        if (criticalDebt > 0) {
            double totalEffort = debtItems.stream()
                    .filter(d -> d.severity() == DebtSeverity.CRITICAL)
                    .mapToDouble(d -> d.estimatedEffortHours() != null ? d.estimatedEffortHours() : 0.0)
                    .sum();

            recommendations.add(QualityRecommendationDto.builder()
                    .title("Address critical technical debt")
                    .description("Found " + criticalDebt + " critical technical debt items requiring immediate attention. " +
                            "Estimated total effort: " + String.format("%.1f", totalEffort) + " hours.")
                    .reason("Critical technical debt poses significant risk to system stability and maintainability.")
                    .expectedImprovement(criticalDebt * 5.0)
                    .affectedDimensions(List.of(QualityDimension.TECHNICAL_DEBT, QualityDimension.MAINTAINABILITY))
                    .priority(RecommendationPriority.CRITICAL)
                    .supportingEvidence(debtItems.stream()
                            .filter(d -> d.severity() == DebtSeverity.CRITICAL)
                            .map(TechnicalDebtItemDto::title)
                            .collect(Collectors.joining("; ")))
                    .build());
        }

        if (highDebt > 0) {
            double totalEffort = debtItems.stream()
                    .filter(d -> d.severity() == DebtSeverity.HIGH)
                    .mapToDouble(d -> d.estimatedEffortHours() != null ? d.estimatedEffortHours() : 0.0)
                    .sum();

            recommendations.add(QualityRecommendationDto.builder()
                    .title("Plan resolution of high-priority technical debt")
                    .description("Found " + highDebt + " high-priority technical debt items. " +
                            "Estimated total effort: " + String.format("%.1f", totalEffort) + " hours.")
                    .reason("High-priority debt should be addressed in the next development cycle.")
                    .expectedImprovement(highDebt * 3.0)
                    .affectedDimensions(List.of(QualityDimension.TECHNICAL_DEBT, QualityDimension.COMPLEXITY))
                    .priority(RecommendationPriority.HIGH)
                    .supportingEvidence(debtItems.stream()
                            .filter(d -> d.severity() == DebtSeverity.HIGH)
                            .map(TechnicalDebtItemDto::title)
                            .collect(Collectors.joining("; ")))
                    .build());
        }

        long securityDebt = debtItems.stream()
                .filter(d -> d.debtCategory() != null && "SECURITY".equals(d.debtCategory().name())).count();
        if (securityDebt > 0) {
            recommendations.add(QualityRecommendationDto.builder()
                    .title("Resolve security-related technical debt")
                    .description("Found " + securityDebt + " security-related debt items that require attention.")
                    .reason("Security debt poses direct risk to the system and should be prioritized.")
                    .expectedImprovement(securityDebt * 4.0)
                    .affectedDimensions(List.of(QualityDimension.SECURITY))
                    .priority(RecommendationPriority.CRITICAL)
                    .supportingEvidence(debtItems.stream()
                            .filter(d -> d.debtCategory() != null && "SECURITY".equals(d.debtCategory().name()))
                            .map(TechnicalDebtItemDto::title)
                            .collect(Collectors.joining("; ")))
                    .build());
        }

        return recommendations;
    }

    private List<QualityRecommendationDto> generateCouplingRecommendations(List<QualityDimensionScoreDto> scores) {
        List<QualityRecommendationDto> recommendations = new ArrayList<>();

        var couplingScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.COUPLING)
                .findFirst().orElse(null);

        var cohesionScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.COHESION)
                .findFirst().orElse(null);

        if (couplingScore != null && couplingScore.rawScore() != null && couplingScore.rawScore() < MEDIUM_SCORE_THRESHOLD
                && cohesionScore != null && cohesionScore.rawScore() != null && cohesionScore.rawScore() < MEDIUM_SCORE_THRESHOLD) {
            recommendations.add(QualityRecommendationDto.builder()
                    .title("Reduce coupling and improve cohesion")
                    .description("Both coupling (" + String.format("%.1f", couplingScore.rawScore()) +
                            ") and cohesion (" + String.format("%.1f", cohesionScore.rawScore()) +
                            ") scores are below average. Consider refactoring to apply SOLID principles.")
                    .reason("High coupling and low cohesion make the system harder to maintain, test, and extend.")
                    .expectedImprovement(15.0)
                    .affectedDimensions(List.of(QualityDimension.COUPLING, QualityDimension.COHESION, QualityDimension.MODULARITY))
                    .priority(RecommendationPriority.HIGH)
                    .supportingEvidence("Coupling: " + couplingScore.evidence() + "; Cohesion: " + cohesionScore.evidence())
                    .build());
        }

        return recommendations;
    }

    private List<QualityRecommendationDto> generateTestabilityRecommendations(List<QualityDimensionScoreDto> scores) {
        List<QualityRecommendationDto> recommendations = new ArrayList<>();

        var testabilityScore = scores.stream()
                .filter(s -> s.dimension() == QualityDimension.TESTABILITY)
                .findFirst().orElse(null);

        if (testabilityScore != null && testabilityScore.rawScore() != null && testabilityScore.rawScore() < LOW_SCORE_THRESHOLD) {
            recommendations.add(QualityRecommendationDto.builder()
                    .title("Improve testability")
                    .description("Testability score is critically low at " +
                            String.format("%.1f", testabilityScore.rawScore()) +
                            "/100. Introduce interfaces, reduce god components, and eliminate circular dependencies.")
                    .reason("Low testability increases risk of regressions and makes quality assurance difficult.")
                    .expectedImprovement(20.0)
                    .affectedDimensions(List.of(QualityDimension.TESTABILITY, QualityDimension.MODULARITY))
                    .priority(RecommendationPriority.HIGH)
                    .supportingEvidence(testabilityScore.evidence())
                    .build());
        }

        return recommendations;
    }

    private String formatDimension(QualityDimension dimension) {
        String name = dimension.name().replace("_", " ").toLowerCase();
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
