package com.autoarchai.itre.service;

import com.autoarchai.decision.entity.ArchitectureDecision;
import com.autoarchai.decision.repository.ArchitectureDecisionRepository;
import com.autoarchai.itre.dto.*;
import com.autoarchai.itre.engine.CompatibilityEngine;
import com.autoarchai.itre.engine.RecommendationEngine;
import com.autoarchai.itre.engine.RecommendationHistoryTracker;
import com.autoarchai.itre.entity.RecommendationAlternative;
import com.autoarchai.itre.entity.RecommendationExplanation;
import com.autoarchai.itre.entity.RecommendationMetrics;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import com.autoarchai.itre.entity.enums.RecommendationStatus;
import com.autoarchai.itre.entity.enums.TechnologyCategory;
import com.autoarchai.itre.exception.RecommendationNotFoundException;
import com.autoarchai.itre.exception.TechnologyRecommendationException;
import com.autoarchai.itre.repository.*;
import com.autoarchai.model.entity.ArchitectureModel;
import com.autoarchai.model.repository.ArchitectureModelRepository;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.repository.ArchitectureElementRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final RecommendationEngine recommendationEngine;
    private final RecommendationHistoryTracker historyTracker;
    private final CompatibilityEngine compatibilityEngine;
    private final TechnologyRecommendationRepository recommendationRepository;
    private final RecommendationAlternativeRepository alternativeRepository;
    private final RecommendationExplanationRepository explanationRepository;
    private final RecommendationHistoryRepository historyRepository;
    private final RecommendationMetricsRepository metricsRepository;
    private final ArchitectureDecisionRepository decisionRepository;
    private final ArchitectureModelRepository modelRepository;
    private final ArchitectureElementRepository elementRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public List<TechnologyRecommendationDto> generateRecommendations(UUID projectId, TechnologyRecommendationRequest request) {
        long startTime = System.currentTimeMillis();

        ArchitectureModel model = modelRepository.findByProjectIdOrderByVersionDesc(projectId).stream().findFirst()
                .orElseThrow(() -> new TechnologyRecommendationException("No architecture model found for project. Build model first."));

        List<ArchitectureDecision> decisions = decisionRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        List<ArchitectureElement> elements = elementRepository.findByModelId(model.getId());

        Map<String, Object> context = buildContext(decisions, elements, model);

        List<String> aiObservations = request.getAiObservations() != null ? request.getAiObservations() : List.of();

        RecommendationEngine.RecommendationResult result = recommendationEngine.generateRecommendations(
                projectId, model.getId(), decisions, context, aiObservations);

        List<TechnologyRecommendation> savedRecs = new ArrayList<>();
        for (TechnologyRecommendation rec : result.recommendations()) {
            rec.setProjectId(projectId);
            rec.setModelId(model.getId());
            TechnologyRecommendation saved = recommendationRepository.save(rec);
            historyTracker.trackCreation(saved);
            savedRecs.add(saved);

            List<RecommendationAlternative> recAlts = result.alternatives().stream()
                    .filter(a -> a.getCategory() == saved.getCategory())
                    .collect(Collectors.toList());
            for (RecommendationAlternative alt : recAlts) {
                alt.setRecommendationId(saved.getId());
                alternativeRepository.save(alt);
            }

            Optional<RecommendationExplanation> explanation = result.explanations().stream()
                    .filter(e -> e.getRecommendationId() != null)
                    .findFirst();
            if (explanation.isPresent()) {
                RecommendationExplanation expl = explanation.get();
                expl.setRecommendationId(saved.getId());
                explanationRepository.save(expl);
            }
        }

        RecommendationMetrics metrics = RecommendationMetrics.builder()
                .projectId(projectId)
                .sessionId(UUID.randomUUID())
                .recommendationsGenerated(savedRecs.size())
                .rulesTriggered(result.rulesTriggered())
                .aiSuggestionsUsed(result.aiSuggestionsUsed())
                .alternativesGenerated(result.alternatives().size())
                .compatibilityIssues(result.compatibility() != null ? result.compatibility().incompatiblePairs() : 0)
                .averageConfidence(savedRecs.stream().mapToDouble(TechnologyRecommendation::getConfidence).average().orElse(0.0))
                .executionTimeMs(System.currentTimeMillis() - startTime)
                .architectureModelVersion(model.getVersion())
                .aiProvider(request.getAiProvider())
                .build();
        metricsRepository.save(metrics);

        return savedRecs.stream().map(this::toDto).collect(Collectors.toList());
    }

    @Cacheable(value = "technologyRecommendations", key = "#projectId")
    public List<TechnologyRecommendationDto> getRecommendations(UUID projectId) {
        return recommendationRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public TechnologyRecommendationDto getRecommendationById(UUID recommendationId) {
        TechnologyRecommendation rec = recommendationRepository.findById(recommendationId)
                .orElseThrow(() -> new RecommendationNotFoundException("Recommendation not found: " + recommendationId));
        return toDto(rec);
    }

    public List<TechnologyRecommendationDto> getRecommendationsByCategory(UUID projectId, String category) {
        return recommendationRepository.findByProjectIdAndCategoryOrderByCreatedAtDesc(projectId, category).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getHistory(UUID projectId) {
        return historyRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(h -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("id", h.getId().toString());
                    map.put("technologyName", h.getTechnologyName());
                    map.put("category", h.getCategory().name());
                    map.put("version", h.getVersion());
                    map.put("changeType", h.getChangeType().name());
                    map.put("createdAt", h.getCreatedAt().toString());
                    return map;
                })
                .collect(Collectors.toList());
    }

    public List<TechnologyAlternativeDto> getAlternatives(UUID projectId) {
        List<TechnologyRecommendation> recs = recommendationRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        List<RecommendationAlternative> allAlts = new ArrayList<>();
        for (TechnologyRecommendation rec : recs) {
            allAlts.addAll(alternativeRepository.findByRecommendationIdOrderByRankAsc(rec.getId()));
        }
        return allAlts.stream().map(this::toAltDto).collect(Collectors.toList());
    }

    public CompatibilityCheckResultDto getCompatibility(UUID projectId) {
        List<TechnologyRecommendation> recs = recommendationRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        List<RecommendationAlternative> allAlts = new ArrayList<>();
        for (TechnologyRecommendation rec : recs) {
            allAlts.addAll(alternativeRepository.findByRecommendationIdOrderByRankAsc(rec.getId()));
        }
        return compatibilityEngine.checkCompatibility(recs, allAlts);
    }

    public TechnologyRecommendationSummaryDto getSummary(UUID projectId) {
        List<TechnologyRecommendation> recs = recommendationRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        Map<String, Integer> byCategory = recs.stream()
                .collect(Collectors.groupingBy(r -> r.getCategory().name(), Collectors.summingInt(r -> 1)));
        double avgConf = recs.stream().mapToDouble(TechnologyRecommendation::getConfidence).average().orElse(0.0);
        RecommendationMetrics metrics = metricsRepository.findTopByProjectIdOrderByCreatedAtDesc(projectId);

        return TechnologyRecommendationSummaryDto.builder()
                .totalRecommendations(recs.size())
                .byCategory(byCategory)
                .averageConfidence(avgConf)
                .rulesTriggered(metrics != null ? metrics.getRulesTriggered() : 0)
                .aiSuggestionsUsed(metrics != null ? metrics.getAiSuggestionsUsed() : 0)
                .compatibilityIssues(metrics != null ? metrics.getCompatibilityIssues() : 0)
                .alternativesGenerated(metrics != null ? metrics.getAlternativesGenerated() : 0)
                .build();
    }

    public String exportRecommendations(UUID projectId, String format) {
        List<TechnologyRecommendation> recs = recommendationRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        TechnologyRecommendationExportDto export = buildExport(projectId, recs);
        try {
            if ("yaml".equalsIgnoreCase(format)) {
                return new com.fasterxml.jackson.databind.ObjectMapper(
                        new com.fasterxml.jackson.dataformat.yaml.YAMLFactory())
                        .writeValueAsString(export);
            }
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(export);
        } catch (Exception e) {
            throw new TechnologyRecommendationException("Failed to export recommendations", e);
        }
    }

    public String exportRecommendationsMarkdown(UUID projectId) {
        List<TechnologyRecommendation> recs = recommendationRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        StringBuilder md = new StringBuilder();
        md.append("# Technology Recommendations\n\n");
        md.append("Project: ").append(projectId).append("\n\n");

        Map<TechnologyCategory, List<TechnologyRecommendation>> byCategory = recs.stream()
                .collect(Collectors.groupingBy(TechnologyRecommendation::getCategory));

        for (Map.Entry<TechnologyCategory, List<TechnologyRecommendation>> entry : byCategory.entrySet()) {
            md.append("## ").append(entry.getKey().name().replace("_", " ")).append("\n\n");
            for (TechnologyRecommendation rec : entry.getValue()) {
                md.append("### ").append(rec.getTechnologyName()).append("\n\n");
                md.append("- **Confidence**: ").append(String.format("%.2f", rec.getConfidence())).append("\n");
                md.append("- **Priority**: ").append(rec.getPriority().name()).append("\n");
                md.append("- **Reason**: ").append(rec.getReason()).append("\n\n");

                List<RecommendationAlternative> alts = alternativeRepository.findByRecommendationIdOrderByRankAsc(rec.getId());
                if (!alts.isEmpty()) {
                    md.append("**Alternatives:**\n\n");
                    for (RecommendationAlternative alt : alts) {
                        md.append("1. **").append(alt.getTechnologyName()).append("** (confidence: ")
                          .append(String.format("%.2f", alt.getConfidence())).append(")\n");
                        md.append("   - Pros: ").append(alt.getPros()).append("\n");
                        md.append("   - Cons: ").append(alt.getCons()).append("\n\n");
                    }
                }

                Optional<RecommendationExplanation> explOpt = explanationRepository.findByRecommendationId(rec.getId());
                if (explOpt.isPresent()) {
                    RecommendationExplanation expl = explOpt.get();
                    md.append("**Why:** ").append(expl.getWhy()).append("\n\n");
                    md.append("**Trade-offs:** ").append(expl.getTradeOffs()).append("\n\n");
                }
                md.append("---\n\n");
            }
        }
        return md.toString();
    }

    private Map<String, Object> buildContext(List<ArchitectureDecision> decisions,
            List<ArchitectureElement> elements, ArchitectureModel model) {
        Map<String, Object> context = new HashMap<>();
        Map<String, Object> reqs = new HashMap<>();

        for (ArchitectureDecision decision : decisions) {
            String name = decision.getDecisionName().toLowerCase();
            String reason = decision.getReason() != null ? decision.getReason().toLowerCase() : "";

            if (name.contains("microservice") || reason.contains("microservice")) reqs.put("microservices", true);
            if (name.contains("event") || reason.contains("event_driven")) reqs.put("real_time_messaging", true);
            if (name.contains("cache") || reason.contains("cache")) reqs.put("read_heavy", true);
            if (name.contains("database") || reason.contains("database") || reason.contains("sql")) reqs.put("strong_consistency", true);
            if (name.contains("security") || reason.contains("security") || reason.contains("auth")) reqs.put("sso", true);
            if (name.contains("container") || reason.contains("container") || reason.contains("kubernetes")) reqs.put("containerized", true);
            if (name.contains("scaling") || reason.contains("scaling")) reqs.put("auto_scaling", true);
            if (name.contains("monitoring") || reason.contains("monitoring")) reqs.put("infrastructure_monitoring", true);
        }

        reqs.put("average_confidence", decisions.stream()
                .mapToDouble(d -> d.getConfidence() != null ? d.getConfidence() : 0.5)
                .average().orElse(0.5) * 100);

        context.put("requirements", reqs);
        return context;
    }

    private TechnologyRecommendationExportDto buildExport(UUID projectId, List<TechnologyRecommendation> recs) {
        List<TechnologyRecommendationExportDto.ExportedRecommendation> exported = recs.stream()
                .map(rec -> {
                    List<RecommendationAlternative> alts = alternativeRepository.findByRecommendationIdOrderByRankAsc(rec.getId());
                    Optional<RecommendationExplanation> explOpt = explanationRepository.findByRecommendationId(rec.getId());

                    return TechnologyRecommendationExportDto.ExportedRecommendation.builder()
                            .technologyName(rec.getTechnologyName())
                            .category(rec.getCategory().name())
                            .reason(rec.getReason())
                            .confidence(rec.getConfidence())
                            .priority(rec.getPriority().name())
                            .status(rec.getStatus().name())
                            .alternatives(alts.stream().map(a -> TechnologyRecommendationExportDto.ExportedAlternative.builder()
                                    .technologyName(a.getTechnologyName())
                                    .category(a.getCategory().name())
                                    .rank(a.getRank())
                                    .pros(a.getPros())
                                    .cons(a.getCons())
                                    .tradeOffs(a.getTradeOffs())
                                    .whenToChoose(a.getWhenToChoose())
                                    .confidence(a.getConfidence())
                                    .build()).toList())
                            .explanation(explOpt.map(e -> TechnologyRecommendationExportDto.ExportedExplanation.builder()
                                    .why(e.getWhy())
                                    .whyNot(e.getWhyNot())
                                    .evidence(e.getEvidence())
                                    .tradeOffs(e.getTradeOffs())
                                    .architectureReferences(e.getArchitectureReferences())
                                    .engineeringRules(e.getEngineeringRules())
                                    .build()).orElse(null))
                            .build();
                }).collect(java.util.stream.Collectors.toList());

        TechnologyRecommendationSummaryDto summary = getSummary(projectId);

        return TechnologyRecommendationExportDto.builder()
                .formatVersion("1.0.0")
                .projectId(projectId.toString())
                .recommendations(exported)
                .summary(summary)
                .build();
    }

    private TechnologyRecommendationDto toDto(TechnologyRecommendation rec) {
        List<RecommendationAlternative> alts = alternativeRepository.findByRecommendationIdOrderByRankAsc(rec.getId());
        Optional<RecommendationExplanation> explOpt = explanationRepository.findByRecommendationId(rec.getId());

        return TechnologyRecommendationDto.builder()
                .id(rec.getId().toString())
                .technologyName(rec.getTechnologyName())
                .category(rec.getCategory())
                .reason(rec.getReason())
                .confidence(rec.getConfidence())
                .priority(rec.getPriority().name())
                .status(rec.getStatus().name())
                .version(rec.getVersion())
                .ruleMatchScore(rec.getRuleMatchScore())
                .architectureConsistencyScore(rec.getArchitectureConsistencyScore())
                .requirementConfidenceScore(rec.getRequirementConfidenceScore())
                .decisionConfidenceScore(rec.getDecisionConfidenceScore())
                .aiAgreementScore(rec.getAiAgreementScore())
                .supportingRequirementIds(rec.getSupportingRequirementIds())
                .supportingDecisionIds(rec.getSupportingDecisionIds())
                .supportingElementIds(rec.getSupportingElementIds())
                .supportingRuleIds(rec.getSupportingRuleIds())
                .supportingAiObservation(rec.getSupportingAiObservation())
                .alternatives(alts.stream().map(this::toAltDto).collect(Collectors.toList()))
                .explanation(explOpt.map(this::toExplDto).orElse(null))
                .createdAt(rec.getCreatedAt() != null ? rec.getCreatedAt().toString() : null)
                .updatedAt(rec.getUpdatedAt() != null ? rec.getUpdatedAt().toString() : null)
                .build();
    }

    private TechnologyAlternativeDto toAltDto(RecommendationAlternative alt) {
        return TechnologyAlternativeDto.builder()
                .id(alt.getId().toString())
                .technologyName(alt.getTechnologyName())
                .category(alt.getCategory())
                .rank(alt.getRank())
                .pros(alt.getPros())
                .cons(alt.getCons())
                .tradeOffs(alt.getTradeOffs())
                .whenToChoose(alt.getWhenToChoose())
                .confidence(alt.getConfidence())
                .build();
    }

    private RecommendationExplanationDto toExplDto(RecommendationExplanation expl) {
        return RecommendationExplanationDto.builder()
                .id(expl.getId().toString())
                .why(expl.getWhy())
                .whyNot(expl.getWhyNot())
                .evidence(expl.getEvidence())
                .tradeOffs(expl.getTradeOffs())
                .architectureReferences(expl.getArchitectureReferences())
                .engineeringRules(expl.getEngineeringRules())
                .aiConsulted(expl.getAiConsulted())
                .aiRecommendation(expl.getAiRecommendation())
                .ruleAiAgreement(expl.getRuleAiAgreement())
                .build();
    }
}
