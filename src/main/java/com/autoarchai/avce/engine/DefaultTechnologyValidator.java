package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.TechnologyCompatibilityDto;
import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.knowledge.TechnologyCompatibilityRule;
import com.autoarchai.avce.knowledge.ValidationKnowledgeBase;
import com.autoarchai.itre.entity.TechnologyRecommendation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component("avceTechnologyValidator")
@RequiredArgsConstructor
@Slf4j
public class DefaultTechnologyValidator implements TechnologyValidator {

    @Qualifier("avceKnowledgeBase")
    private final ValidationKnowledgeBase knowledgeBase;

    @Override
    public List<TechnologyCompatibilityDto> validateTechnologies(List<TechnologyRecommendation> recommendations) {
        List<TechnologyCompatibilityDto> results = new ArrayList<>();
        List<TechnologyCompatibilityRule> rules = knowledgeBase.getCompatibilityRules();

        for (int i = 0; i < recommendations.size(); i++) {
            for (int j = i + 1; j < recommendations.size(); j++) {
                TechnologyRecommendation rec1 = recommendations.get(i);
                TechnologyRecommendation rec2 = recommendations.get(j);
                String techA = rec1.getTechnologyName();
                String techB = rec2.getTechnologyName();

                boolean ruleFound = false;
                for (TechnologyCompatibilityRule rule : rules) {
                    if (matchesPair(rule, techA, techB)) {
                        results.add(buildFromRule(rule, techA, techB));
                        ruleFound = true;
                        break;
                    }
                }

                if (!ruleFound) {
                    results.add(TechnologyCompatibilityDto.builder()
                            .technologyA(techA)
                            .technologyB(techB)
                            .isCompatible(true)
                            .compatibilityStatus("COMPATIBLE")
                            .description("No compatibility rule found for " + techA + " and " + techB)
                            .recommendation("No action required.")
                            .build());
                }
            }
        }

        log.debug("Validated {} technology pairs, found {} compatibility results", countPairs(recommendations), results.size());
        return results;
    }

    private boolean matchesPair(TechnologyCompatibilityRule rule, String techA, String techB) {
        String ruleA = rule.getTechnologyA();
        String ruleB = rule.getTechnologyB();

        return (ruleA.equalsIgnoreCase(techA) && ruleB.equalsIgnoreCase(techB))
                || (ruleA.equalsIgnoreCase(techB) && ruleB.equalsIgnoreCase(techA));
    }

    private TechnologyCompatibilityDto buildFromRule(TechnologyCompatibilityRule rule, String techA, String techB) {
        return TechnologyCompatibilityDto.builder()
                .technologyA(techA)
                .technologyB(techB)
                .isCompatible(rule.isCompatible())
                .compatibilityStatus(rule.isCompatible() ? "COMPATIBLE" : rule.getSeverity().name())
                .description(rule.getDescription())
                .recommendation(rule.getRecommendation())
                .build();
    }

    private int countPairs(List<TechnologyRecommendation> recommendations) {
        int n = recommendations.size();
        return n * (n - 1) / 2;
    }
}
