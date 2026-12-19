package com.autoarchai.itre.engine;

import com.autoarchai.itre.config.TechnologyRecommendationProperties;
import com.autoarchai.itre.dto.*;
import com.autoarchai.itre.entity.RecommendationAlternative;
import com.autoarchai.itre.entity.RecommendationExplanation;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import com.autoarchai.itre.entity.enums.*;
import com.autoarchai.itre.knowledge.TechnologyEntry;
import com.autoarchai.itre.knowledge.TechnologyKnowledgeBase;
import com.autoarchai.itre.rules.TechnologyRuleEvaluationResult;
import com.autoarchai.itre.rules.TechnologyRuleEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component("itreRecommendationEngine")
@RequiredArgsConstructor
@Slf4j
public class RecommendationEngine implements TechnologyRecommendationEngine {

    private final TechnologyRuleEngine ruleEngine;
    private final TechnologyKnowledgeBase knowledgeBase;
    private final AlternativeEngine alternativeEngine;
    private final ExplanationEngine explanationEngine;
    private final CompatibilityEngine compatibilityEngine;
    private final TechnologyRecommendationProperties properties;

    public RecommendationResult generateRecommendations(UUID projectId, UUID modelId,
            List<com.autoarchai.decision.entity.ArchitectureDecision> decisions,
            Map<String, Object> context,
            List<String> aiObservations) {

        long startTime = System.currentTimeMillis();
        List<TechnologyRecommendation> recommendations = new ArrayList<>();
        List<RecommendationAlternative> allAlternatives = new ArrayList<>();
        List<RecommendationExplanation> allExplanations = new ArrayList<>();
        int rulesTriggered = 0;
        int aiSuggestionsUsed = 0;

        TechnologyRuleEvaluationResult.EvaluationSummary ruleSummary = ruleEngine.evaluate(context);
        rulesTriggered = ruleSummary.matchedCount();

        for (TechnologyRuleEvaluationResult matchedRule : ruleSummary.matchedRules()) {
            TechnologyEntry techEntry = knowledgeBase.getEntry(matchedRule.recommendation());
            if (techEntry == null) continue;

            double ruleScore = Math.min(matchedRule.priority() / 100.0, 1.0);
            double consistencyScore = calculateArchitectureConsistency(techEntry, context);
            double reqConfidence = calculateRequirementConfidence(context);
            double decisionConfidence = calculateDecisionConfidence(decisions);
            double aiScore = calculateAiAgreement(matchedRule.recommendation(), aiObservations);

            double finalConfidence = calculateConfidence(ruleScore, consistencyScore, reqConfidence, decisionConfidence, aiScore);

            RecommendationPriority priority = determinePriority(matchedRule.priority());
            String reason = buildReason(matchedRule, techEntry, decisions);

            TechnologyRecommendation rec = TechnologyRecommendation.builder()
                    .projectId(projectId)
                    .modelId(modelId)
                    .technologyName(techEntry.name())
                    .category(techEntry.category())
                    .reason(reason)
                    .confidence(finalConfidence)
                    .priority(priority)
                    .status(RecommendationStatus.PROPOSED)
                    .version(1)
                    .supportingRequirementIds(extractRequirementIds(decisions))
                    .supportingDecisionIds(extractDecisionIds(decisions))
                    .supportingRuleIds(matchedRule.ruleId())
                    .supportingAiObservation(aiScore > 0 ? "AI agreed with rule recommendation" : null)
                    .ruleMatchScore(ruleScore)
                    .architectureConsistencyScore(consistencyScore)
                    .requirementConfidenceScore(reqConfidence)
                    .decisionConfidenceScore(decisionConfidence)
                    .aiAgreementScore(aiScore)
                    .build();
            recommendations.add(rec);

            List<RecommendationAlternative> alternatives = alternativeEngine.generateAlternatives(
                    techEntry.category(), matchedRule.alternatives(), knowledgeBase, context);
            allAlternatives.addAll(alternatives);

            RecommendationExplanation explanation = explanationEngine.generateExplanation(
                    rec, techEntry, matchedRule, decisions, aiObservations);
            allExplanations.add(explanation);

            if (aiScore > 0) aiSuggestionsUsed++;
        }

        if (recommendations.isEmpty() && !ruleSummary.matchedRules().isEmpty()) {
            log.warn("Rules matched but no technology entries found for recommendations");
        }

        CompatibilityCheckResultDto compatibility = compatibilityEngine.checkCompatibility(recommendations, allAlternatives);

        long executionTime = System.currentTimeMillis() - startTime;

        return new RecommendationResult(recommendations, allAlternatives, allExplanations,
                compatibility, rulesTriggered, aiSuggestionsUsed, executionTime);
    }

    private double calculateConfidence(double ruleScore, double consistencyScore,
            double reqConfidence, double decisionConfidence, double aiScore) {
        var w = properties.getConfidenceWeights();
        double base = (ruleScore * w.getRuleMatch()) + (consistencyScore * w.getArchitectureConsistency()) +
                      (reqConfidence * w.getRequirementConfidence()) + (decisionConfidence * w.getDecisionConfidence()) +
                      (aiScore * w.getAiAgreement());
        return Math.min(Math.max(base, 0.0), 1.0);
    }

    private double calculateArchitectureConsistency(TechnologyEntry techEntry, Map<String, Object> context) {
        var cb = properties.getConsistencyBonuses();
        double score = cb.getBase();
        if (context.containsKey("requirements.microservices") && Boolean.TRUE.equals(context.get("requirements.microservices"))) {
            if (techEntry.name().contains("Spring Boot") || techEntry.name().contains("Kubernetes")) score += cb.getMicroservicesMatch();
        }
        if (context.containsKey("requirements.real_time_messaging") && Boolean.TRUE.equals(context.get("requirements.real_time_messaging"))) {
            if (techEntry.name().contains("Kafka")) score += cb.getMessagingMatch();
        }
        if (context.containsKey("requirements.read_heavy") && Boolean.TRUE.equals(context.get("requirements.read_heavy"))) {
            if (techEntry.name().contains("Redis") || techEntry.name().contains("Caffeine")) score += cb.getCachingMatch();
        }
        return Math.min(score, 1.0);
    }

    private double calculateRequirementConfidence(Map<String, Object> context) {
        Object conf = context.get("requirements.average_confidence");
        if (conf instanceof Number n) return n.doubleValue() / 100.0;
        return 0.5;
    }

    private double calculateDecisionConfidence(List<com.autoarchai.decision.entity.ArchitectureDecision> decisions) {
        if (decisions == null || decisions.isEmpty()) return 0.5;
        double avg = decisions.stream()
                .mapToDouble(d -> d.getConfidence() != null ? d.getConfidence() : 0.5)
                .average().orElse(0.5);
        return avg;
    }

    private double calculateAiAgreement(String recommendation, List<String> aiObservations) {
        if (aiObservations == null || aiObservations.isEmpty()) return 0.0;
        for (String obs : aiObservations) {
            if (obs.toLowerCase().contains(recommendation.toLowerCase().replace("tech-", ""))) {
                return 0.8;
            }
        }
        return 0.0;
    }

    private RecommendationPriority determinePriority(int rulePriority) {
        var pt = properties.getPriorityThresholds();
        if (rulePriority >= pt.getCritical()) return RecommendationPriority.CRITICAL;
        if (rulePriority >= pt.getHigh()) return RecommendationPriority.HIGH;
        if (rulePriority >= pt.getMedium()) return RecommendationPriority.MEDIUM;
        return RecommendationPriority.LOW;
    }

    private String buildReason(TechnologyRuleEvaluationResult rule, TechnologyEntry techEntry,
            List<com.autoarchai.decision.entity.ArchitectureDecision> decisions) {
        StringBuilder sb = new StringBuilder();
        sb.append("Rule ").append(rule.ruleId()).append(": ").append(rule.rationale());
        sb.append(". Technology '").append(techEntry.name()).append("' matches because: ");
        sb.append(techEntry.description());
        if (!techEntry.strengths().isEmpty()) {
            sb.append(". Key strengths: ").append(String.join(", ", techEntry.strengths().subList(0, Math.min(3, techEntry.strengths().size()))));
        }
        return sb.toString();
    }

    private String extractRequirementIds(List<com.autoarchai.decision.entity.ArchitectureDecision> decisions) {
        if (decisions == null) return "";
        return decisions.stream()
                .map(d -> d.getSupportingRequirements())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(","));
    }

    private String extractDecisionIds(List<com.autoarchai.decision.entity.ArchitectureDecision> decisions) {
        if (decisions == null) return "";
        return decisions.stream()
                .map(d -> d.getDecisionId())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(","));
    }

    public record RecommendationResult(
            List<TechnologyRecommendation> recommendations,
            List<RecommendationAlternative> alternatives,
            List<RecommendationExplanation> explanations,
            CompatibilityCheckResultDto compatibility,
            int rulesTriggered,
            int aiSuggestionsUsed,
            long executionTimeMs
    ) {}
}
