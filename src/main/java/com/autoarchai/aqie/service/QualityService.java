package com.autoarchai.aqie.service;

import com.autoarchai.aqie.config.QualityEngineProperties;
import com.autoarchai.aqie.dto.*;
import com.autoarchai.aqie.engine.*;
import com.autoarchai.aqie.entity.*;
import com.autoarchai.aqie.exception.QualityEvaluationException;
import com.autoarchai.aqie.exception.QualityReportNotFoundException;
import com.autoarchai.aqie.metrics.AqieMetrics;
import com.autoarchai.aqie.repository.*;
import com.autoarchai.avce.dto.ValidationReportDto;
import com.autoarchai.avce.service.ValidationService;
import com.autoarchai.model.dto.ArchitectureModelDto;
import com.autoarchai.model.service.ArchitectureService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class QualityService {

    private final ScoringEngine scoringEngine;
    private final TechnicalDebtEngine technicalDebtEngine;
    private final QualityRecommendationEngine recommendationEngine;
    private final ReportGenerator reportGenerator;
    private final ValidationService validationService;
    private final ArchitectureService architectureService;
    private final QualityEvaluationRepository evaluationRepository;
    private final QualityDimensionScoreRepository dimensionScoreRepository;
    private final QualityDebtItemRepository debtItemRepository;
    private final QualityRecommendationRepository recommendationRepository;
    private final QualityReportRepository qualityReportRepository;
    private final AqieMetrics aqieMetrics;
    private final QualityEngineProperties properties;

    public QualityEvaluationDto evaluate(UUID projectId, UUID validationReportId) {
        long startTime = System.currentTimeMillis();
        log.info("Starting quality evaluation for project={}, validationReport={}", projectId, validationReportId);

        QualityEvaluation evaluation = QualityEvaluation.builder()
                .projectId(projectId)
                .validationReportId(validationReportId)
                .evaluationStatus(EvaluationStatus.RUNNING)
                .build();
        evaluation = evaluationRepository.save(evaluation);

        try {
            ValidationReportDto validationReport = validationService.getLatestReport(projectId);
            ArchitectureModelDto architectureModel = null;
            try {
                architectureModel = architectureService.getModel(projectId);
            } catch (Exception e) {
                log.warn("No architecture model found for project={}: {}", projectId, e.getMessage());
            }

            List<QualityDimensionScoreDto> dimensionScores = scoringEngine.score(projectId, validationReport, architectureModel);
            List<TechnicalDebtItemDto> debtItems = technicalDebtEngine.estimateDebt(projectId, validationReport);
            List<QualityRecommendationDto> recommendations = recommendationEngine.generateRecommendations(dimensionScores, debtItems);

            double overallScore = calculateOverallScore(dimensionScores);

            saveDimensionScores(evaluation.getId(), dimensionScores);
            saveDebtItems(evaluation.getId(), debtItems);
            saveRecommendations(evaluation.getId(), recommendations);

            long executionTime = System.currentTimeMillis() - startTime;
            evaluation.setEvaluationStatus(EvaluationStatus.COMPLETED);
            evaluation.setOverallQualityScore(overallScore);
            evaluation.setTotalDimensionsEvaluated(dimensionScores.size());
            evaluation.setTotalRecommendations(recommendations.size());
            evaluation.setTotalDebtItems(debtItems.size());
            evaluation.setExecutionTimeMs(executionTime);
            evaluation = evaluationRepository.save(evaluation);

            aqieMetrics.recordExecution(executionTime);
            aqieMetrics.recordEvaluation(dimensionScores.size(), recommendations.size(), debtItems.size());

            log.info("Quality evaluation completed: score={}, dimensions={}, recommendations={}, debt={}, time={}ms",
                    String.format("%.1f", overallScore), dimensionScores.size(), recommendations.size(), debtItems.size(), executionTime);

            return reconstructEvaluation(evaluation);

        } catch (Exception e) {
            evaluation.setEvaluationStatus(EvaluationStatus.FAILED);
            evaluation.setErrorMessage(e.getMessage());
            evaluation.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            evaluationRepository.save(evaluation);
            aqieMetrics.recordFailure();
            throw new QualityEvaluationException("Quality evaluation failed: " + e.getMessage(), e);
        }
    }

    public QualityEvaluationDto getLatestEvaluation(UUID projectId) {
        QualityEvaluation evaluation = evaluationRepository.findLatestByProjectId(projectId);
        if (evaluation == null) {
            throw new QualityReportNotFoundException("No quality evaluation found for project: " + projectId);
        }
        return reconstructEvaluation(evaluation);
    }

    public List<QualityEvaluationDto> getEvaluationHistory(UUID projectId) {
        return evaluationRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(this::reconstructEvaluation)
                .toList();
    }

    public String getReport(UUID projectId, ReportFormat format) {
        QualityEvaluationDto evaluation = getLatestEvaluation(projectId);
        String content = switch (format) {
            case JSON -> reportGenerator.generateJson(evaluation);
            case YAML -> reportGenerator.generateYaml(evaluation);
            case MARKDOWN -> reportGenerator.generateMarkdown(evaluation);
            case HTML -> reportGenerator.generateHtml(evaluation);
        };

        QualityReport report = QualityReport.builder()
                .evaluationId(evaluation.id())
                .projectId(projectId)
                .reportFormat(format)
                .reportContent(content)
                .build();
        qualityReportRepository.save(report);
        aqieMetrics.recordReportGenerated();

        return content;
    }

    public List<QualityRecommendationDto> getRecommendations(UUID projectId) {
        QualityEvaluation evaluation = evaluationRepository.findLatestByProjectId(projectId);
        if (evaluation == null) {
            throw new QualityReportNotFoundException("No quality evaluation found for project: " + projectId);
        }
        return recommendationRepository.findByEvaluationIdOrderByCreatedAtDesc(evaluation.getId()).stream()
                .map(this::toRecommendationDto)
                .toList();
    }

    public QualityMetricsDto getMetrics(UUID projectId) {
        List<QualityEvaluation> evaluations = evaluationRepository.findByProjectIdOrderByCreatedAtDesc(projectId);

        long totalEvaluations = evaluations.size();
        long totalExecutionTime = evaluations.stream().mapToLong(e -> e.getExecutionTimeMs() != null ? e.getExecutionTimeMs() : 0).sum();
        double avgExecutionTime = totalEvaluations > 0 ? (double) totalExecutionTime / totalEvaluations : 0.0;

        long totalDimensions = evaluations.stream().mapToLong(e -> e.getTotalDimensionsEvaluated() != null ? e.getTotalDimensionsEvaluated() : 0).sum();
        long totalRecommendations = evaluations.stream().mapToLong(e -> e.getTotalRecommendations() != null ? e.getTotalRecommendations() : 0).sum();
        long totalDebtItems = evaluations.stream().mapToLong(e -> e.getTotalDebtItems() != null ? e.getTotalDebtItems() : 0).sum();

        double avgQualityScore = evaluations.stream()
                .filter(e -> e.getOverallQualityScore() != null && e.getEvaluationStatus() == EvaluationStatus.COMPLETED)
                .mapToDouble(QualityEvaluation::getOverallQualityScore)
                .average().orElse(0.0);

        Map<EvaluationStatus, Long> byStatus = evaluations.stream()
                .collect(Collectors.groupingBy(QualityEvaluation::getEvaluationStatus, Collectors.counting()));

        return QualityMetricsDto.builder()
                .totalEvaluations(totalEvaluations)
                .totalExecutionTimeMs(totalExecutionTime)
                .averageExecutionTimeMs(avgExecutionTime)
                .totalDimensionsEvaluated(totalDimensions)
                .totalRecommendationsGenerated(totalRecommendations)
                .totalDebtItemsFound(totalDebtItems)
                .averageQualityScore(avgQualityScore)
                .evaluationsByStatus(byStatus)
                .build();
    }

    private QualityEvaluationDto reconstructEvaluation(QualityEvaluation evaluation) {
        List<QualityDimensionScoreDto> dimensionScores = dimensionScoreRepository
                .findByEvaluationIdOrderByCreatedAtDesc(evaluation.getId()).stream()
                .map(this::toDimensionScoreDto)
                .toList();

        List<TechnicalDebtItemDto> debtItems = debtItemRepository
                .findByEvaluationIdOrderByCreatedAtDesc(evaluation.getId()).stream()
                .map(this::toDebtItemDto)
                .toList();

        List<QualityRecommendationDto> recommendations = recommendationRepository
                .findByEvaluationIdOrderByCreatedAtDesc(evaluation.getId()).stream()
                .map(this::toRecommendationDto)
                .toList();

        Map<QualityDimension, Double> scoresByDimension = dimensionScores.stream()
                .collect(Collectors.toMap(
                        QualityDimensionScoreDto::dimension,
                        ds -> ds.rawScore() != null ? ds.rawScore() : 0.0,
                        (a, b) -> a
                ));

        return QualityEvaluationDto.builder()
                .id(evaluation.getId())
                .projectId(evaluation.getProjectId())
                .validationReportId(evaluation.getValidationReportId())
                .architectureModelId(evaluation.getArchitectureModelId())
                .evaluationStatus(evaluation.getEvaluationStatus())
                .overallQualityScore(evaluation.getOverallQualityScore())
                .totalDimensionsEvaluated(evaluation.getTotalDimensionsEvaluated())
                .totalRecommendations(evaluation.getTotalRecommendations())
                .totalDebtItems(evaluation.getTotalDebtItems())
                .executionTimeMs(evaluation.getExecutionTimeMs())
                .dimensionScores(dimensionScores)
                .debtItems(debtItems)
                .recommendations(recommendations)
                .scoresByDimension(scoresByDimension)
                .createdAt(evaluation.getCreatedAt())
                .build();
    }

    private void saveDimensionScores(UUID evaluationId, List<QualityDimensionScoreDto> scores) {
        for (QualityDimensionScoreDto score : scores) {
            QualityDimensionScore entity = QualityDimensionScore.builder()
                    .evaluationId(evaluationId)
                    .dimension(score.dimension())
                    .rawScore(score.rawScore())
                    .weightedScore(score.weightedScore())
                    .weight(score.weight())
                    .evidence(score.evidence())
                    .ruleReferences(score.ruleReferences())
                    .validationReferences(score.validationReferences())
                    .technologyReferences(score.technologyReferences())
                    .architectureReferences(score.architectureReferences())
                    .confidence(score.confidence())
                    .build();
            dimensionScoreRepository.save(entity);
        }
    }

    private void saveDebtItems(UUID evaluationId, List<TechnicalDebtItemDto> items) {
        for (TechnicalDebtItemDto item : items) {
            QualityDebtItem entity = QualityDebtItem.builder()
                    .evaluationId(evaluationId)
                    .debtCategory(item.debtCategory())
                    .title(item.title())
                    .description(item.description())
                    .severity(item.severity())
                    .impact(item.impact())
                    .estimatedEffortHours(item.estimatedEffortHours())
                    .priority(item.priority())
                    .affectedComponents(item.affectedComponents() != null ? String.join(",", item.affectedComponents()) : null)
                    .evidence(item.evidence())
                    .recommendation(item.recommendation())
                    .build();
            debtItemRepository.save(entity);
        }
    }

    private void saveRecommendations(UUID evaluationId, List<QualityRecommendationDto> recommendations) {
        for (QualityRecommendationDto rec : recommendations) {
            QualityRecommendation entity = QualityRecommendation.builder()
                    .evaluationId(evaluationId)
                    .title(rec.title())
                    .description(rec.description())
                    .reason(rec.reason())
                    .expectedImprovement(rec.expectedImprovement())
                    .affectedDimensions(rec.affectedDimensions() != null ?
                            rec.affectedDimensions().stream().map(QualityDimension::name).collect(Collectors.joining(",")) : "")
                    .priority(rec.priority())
                    .supportingEvidence(rec.supportingEvidence())
                    .affectedComponents(rec.affectedComponents() != null ? String.join(",", rec.affectedComponents()) : null)
                    .build();
            recommendationRepository.save(entity);
        }
    }

    private double calculateOverallScore(List<QualityDimensionScoreDto> scores) {
        if (scores.isEmpty()) return 0.0;
        double totalWeightedScore = scores.stream()
                .mapToDouble(s -> s.weightedScore() != null ? s.weightedScore() : 0.0)
                .sum();
        double totalWeight = scores.stream()
                .mapToDouble(s -> s.weight() != null ? s.weight() : 1.0)
                .sum();
        return totalWeight > 0 ? totalWeightedScore / totalWeight : 0.0;
    }

    private QualityDimensionScoreDto toDimensionScoreDto(QualityDimensionScore entity) {
        return QualityDimensionScoreDto.builder()
                .dimension(entity.getDimension())
                .rawScore(entity.getRawScore())
                .weightedScore(entity.getWeightedScore())
                .weight(entity.getWeight())
                .evidence(entity.getEvidence())
                .ruleReferences(entity.getRuleReferences())
                .validationReferences(entity.getValidationReferences())
                .technologyReferences(entity.getTechnologyReferences())
                .architectureReferences(entity.getArchitectureReferences())
                .confidence(entity.getConfidence())
                .build();
    }

    private TechnicalDebtItemDto toDebtItemDto(QualityDebtItem entity) {
        return TechnicalDebtItemDto.builder()
                .debtCategory(entity.getDebtCategory())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .severity(entity.getSeverity())
                .impact(entity.getImpact())
                .estimatedEffortHours(entity.getEstimatedEffortHours())
                .priority(entity.getPriority())
                .affectedComponents(entity.getAffectedComponents() != null ?
                        List.of(entity.getAffectedComponents().split(",")) : List.of())
                .evidence(entity.getEvidence())
                .recommendation(entity.getRecommendation())
                .build();
    }

    private QualityRecommendationDto toRecommendationDto(QualityRecommendation entity) {
        return QualityRecommendationDto.builder()
                .title(entity.getTitle())
                .description(entity.getDescription())
                .reason(entity.getReason())
                .expectedImprovement(entity.getExpectedImprovement())
                .affectedDimensions(entity.getAffectedDimensions() != null ?
                        Arrays.stream(entity.getAffectedDimensions().split(","))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .map(QualityDimension::valueOf)
                                .toList() : List.of())
                .priority(entity.getPriority())
                .supportingEvidence(entity.getSupportingEvidence())
                .affectedComponents(entity.getAffectedComponents() != null ?
                        List.of(entity.getAffectedComponents().split(",")) : List.of())
                .build();
    }
}
