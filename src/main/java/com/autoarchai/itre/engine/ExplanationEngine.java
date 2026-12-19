package com.autoarchai.itre.engine;

import com.autoarchai.itre.entity.RecommendationExplanation;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import com.autoarchai.itre.entity.enums.TechnologyCategory;
import com.autoarchai.itre.knowledge.TechnologyEntry;
import com.autoarchai.itre.rules.TechnologyRuleEvaluationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component("itreExplanationEngine")
@RequiredArgsConstructor
@Slf4j
public class ExplanationEngine {

    public RecommendationExplanation generateExplanation(
            TechnologyRecommendation rec,
            TechnologyEntry techEntry,
            TechnologyRuleEvaluationResult rule,
            List<com.autoarchai.decision.entity.ArchitectureDecision> decisions,
            List<String> aiObservations) {

        String why = buildWhy(techEntry, rule, decisions);
        String whyNot = buildWhyNot(techEntry, rule);
        String evidence = buildEvidence(rec, rule, decisions);
        String tradeOffs = buildTradeOffs(techEntry);
        String archRefs = buildArchitectureReferences(decisions);
        String engRules = buildEngineeringRules(rule);
        boolean aiConsulted = aiObservations != null && !aiObservations.isEmpty();
        String aiRec = findAiRecommendation(techEntry, aiObservations);
        boolean agreement = aiConsulted && aiRec != null && !aiRec.isEmpty();

        return RecommendationExplanation.builder()
                .recommendationId(rec.getId())
                .why(why)
                .whyNot(whyNot)
                .evidence(evidence)
                .tradeOffs(tradeOffs)
                .architectureReferences(archRefs)
                .engineeringRules(engRules)
                .aiConsulted(aiConsulted)
                .aiRecommendation(aiRec)
                .ruleAiAgreement(agreement)
                .build();
    }

    private String buildWhy(TechnologyEntry techEntry, TechnologyRuleEvaluationResult rule,
            List<com.autoarchai.decision.entity.ArchitectureDecision> decisions) {
        StringBuilder sb = new StringBuilder();
        sb.append("Recommended ").append(techEntry.name()).append(" because: ");
        sb.append(rule.rationale()).append(". ");
        sb.append("This technology is categorized as ").append(techEntry.category()).append(". ");
        if (!techEntry.strengths().isEmpty()) {
            sb.append("Key strengths include: ").append(String.join(", ", techEntry.strengths().subList(0, Math.min(3, techEntry.strengths().size())))).append(". ");
        }
        sb.append("Maturity level: ").append(techEntry.maturity()).append(". ");
        sb.append("Documentation: ").append(techEntry.documentationUrl());
        return sb.toString();
    }

    private String buildWhyNot(TechnologyEntry techEntry, TechnologyRuleEvaluationResult rule) {
        StringBuilder sb = new StringBuilder();
        sb.append("Alternatives were not chosen because: ");
        if (rule.alternatives() != null && !rule.alternatives().isEmpty()) {
            sb.append("The alternatives have lower priority scores or do not match the specific requirements as closely. ");
        }
        if (!techEntry.weaknesses().isEmpty()) {
            sb.append("Note that ").append(techEntry.name()).append(" has weaknesses: ");
            sb.append(String.join(", ", techEntry.weaknesses().subList(0, Math.min(2, techEntry.weaknesses().size()))));
            sb.append(". These should be considered during implementation.");
        }
        return sb.toString();
    }

    private String buildEvidence(TechnologyRecommendation rec, TechnologyRuleEvaluationResult rule,
            List<com.autoarchai.decision.entity.ArchitectureDecision> decisions) {
        StringBuilder sb = new StringBuilder();
        sb.append("Evidence: Rule match score: ").append(String.format("%.2f", rec.getRuleMatchScore())).append(". ");
        sb.append("Architecture consistency: ").append(String.format("%.2f", rec.getArchitectureConsistencyScore())).append(". ");
        sb.append("Requirement confidence: ").append(String.format("%.2f", rec.getRequirementConfidenceScore())).append(". ");
        sb.append("Decision confidence: ").append(String.format("%.2f", rec.getDecisionConfidenceScore())).append(". ");
        if (rec.getAiAgreementScore() > 0) {
            sb.append("AI agreement score: ").append(String.format("%.2f", rec.getAiAgreementScore())).append(". ");
        }
        sb.append("Final confidence: ").append(String.format("%.2f", rec.getConfidence()));
        return sb.toString();
    }

    private String buildTradeOffs(TechnologyEntry techEntry) {
        StringBuilder sb = new StringBuilder();
        sb.append("Advantages: ").append(String.join("; ", techEntry.strengths())).append(". ");
        sb.append("Disadvantages: ").append(String.join("; ", techEntry.weaknesses())).append(". ");
        sb.append("Performance: ").append(techEntry.performanceCharacteristics()).append(". ");
        sb.append("Scalability: ").append(techEntry.scalability()).append(". ");
        sb.append("Learning curve: ").append(techEntry.learningCurve());
        return sb.toString();
    }

    private String buildArchitectureReferences(List<com.autoarchai.decision.entity.ArchitectureDecision> decisions) {
        if (decisions == null || decisions.isEmpty()) return "No architecture decisions referenced";
        return decisions.stream()
                .map(d -> d.getDecisionId() + " (" + d.getDecisionName() + ")")
                .collect(Collectors.joining("; "));
    }

    private String buildEngineeringRules(TechnologyRuleEvaluationResult rule) {
        return "Rule " + rule.ruleId() + " (priority: " + rule.priority() + "): " + rule.rationale();
    }

    private String findAiRecommendation(TechnologyEntry techEntry, List<String> aiObservations) {
        if (aiObservations == null) return null;
        for (String obs : aiObservations) {
            if (obs.toLowerCase().contains(techEntry.name().toLowerCase()) ||
                obs.toLowerCase().contains(techEntry.category().name().toLowerCase().replace("_", " "))) {
                return obs;
            }
        }
        return null;
    }
}
