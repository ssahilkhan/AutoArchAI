package com.autoarchai.itre.engine;

import com.autoarchai.itre.entity.RecommendationAlternative;
import com.autoarchai.itre.entity.enums.RecommendationPriority;
import com.autoarchai.itre.entity.enums.TechnologyCategory;
import com.autoarchai.itre.knowledge.TechnologyEntry;
import com.autoarchai.itre.knowledge.TechnologyKnowledgeBase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component("itreAlternativeEngine")
@RequiredArgsConstructor
@Slf4j
public class AlternativeEngine {

    private final TechnologyKnowledgeBase knowledgeBase;

    public List<RecommendationAlternative> generateAlternatives(
            TechnologyCategory category,
            List<String> alternativeIds,
            TechnologyKnowledgeBase knowledgeBase,
            Map<String, Object> context) {

        List<RecommendationAlternative> alternatives = new ArrayList<>();
        int rank = 1;

        for (String altId : alternativeIds) {
            TechnologyEntry altEntry = knowledgeBase.getEntry(altId);
            if (altEntry == null) continue;

            double confidence = calculateAlternativeConfidence(altEntry, context);

            RecommendationAlternative alt = RecommendationAlternative.builder()
                    .technologyName(altEntry.name())
                    .category(altEntry.category())
                    .rank(rank++)
                    .pros(String.join("; ", altEntry.strengths()))
                    .cons(String.join("; ", altEntry.weaknesses()))
                    .tradeOffs(buildTradeOffs(altEntry))
                    .whenToChoose(buildWhenToChoose(altEntry, context))
                    .confidence(confidence)
                    .build();
            alternatives.add(alt);
        }

        List<TechnologyEntry> sameCategory = knowledgeBase.getByCategory(category).stream()
                .filter(t -> !alternativeIds.contains(t.id()))
                .collect(Collectors.toList());

        for (TechnologyEntry extra : sameCategory.subList(0, Math.min(2, sameCategory.size()))) {
            boolean alreadyAdded = alternatives.stream()
                    .anyMatch(a -> a.getTechnologyName().equals(extra.name()));
            if (!alreadyAdded) {
                double confidence = calculateAlternativeConfidence(extra, context);
                RecommendationAlternative alt = RecommendationAlternative.builder()
                        .technologyName(extra.name())
                        .category(extra.category())
                        .rank(rank++)
                        .pros(String.join("; ", extra.strengths()))
                        .cons(String.join("; ", extra.weaknesses()))
                        .tradeOffs(buildTradeOffs(extra))
                        .whenToChoose(buildWhenToChoose(extra, context))
                        .confidence(confidence)
                        .build();
                alternatives.add(alt);
            }
        }

        return alternatives;
    }

    private double calculateAlternativeConfidence(TechnologyEntry entry, Map<String, Object> context) {
        double score = 0.5;
        if (entry.maturity() != null) {
            score += switch (entry.maturity()) {
                case MATURE -> 0.2;
                case GROWING -> 0.1;
                default -> 0.0;
            };
        }
        if (entry.scalability() != null) {
            score += switch (entry.scalability()) {
                case HIGH -> 0.15;
                case MEDIUM -> 0.05;
                default -> 0.0;
            };
        }
        if (entry.security() != null) {
            score += switch (entry.security()) {
                case HIGH -> 0.1;
                case MEDIUM -> 0.05;
                default -> 0.0;
            };
        }
        return Math.min(score, 1.0);
    }

    private String buildTradeOffs(TechnologyEntry entry) {
        StringBuilder sb = new StringBuilder();
        sb.append("Strengths: ").append(String.join(", ", entry.strengths()));
        sb.append(". Weaknesses: ").append(String.join(", ", entry.weaknesses()));
        sb.append(". Learning curve: ").append(entry.learningCurve());
        sb.append(". Scalability: ").append(entry.scalability());
        return sb.toString();
    }

    private String buildWhenToChoose(TechnologyEntry entry, Map<String, Object> context) {
        StringBuilder sb = new StringBuilder("Choose ").append(entry.name()).append(" when: ");
        if (!entry.typicalUseCases().isEmpty()) {
            sb.append("use cases include ").append(String.join(", ", entry.typicalUseCases()));
        }
        sb.append(". Best for projects requiring ").append(entry.scalability()).append(" scalability");
        sb.append(" and ").append(entry.maintainability()).append(" maintainability");
        sb.append(". Maturity level: ").append(entry.maturity());
        return sb.toString();
    }
}
