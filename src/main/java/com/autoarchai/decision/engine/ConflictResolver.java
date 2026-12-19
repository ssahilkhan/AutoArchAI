package com.autoarchai.decision.engine;

import com.autoarchai.decision.config.DecisionEngineProperties;
import com.autoarchai.decision.dto.ConflictResolutionResult;
import com.autoarchai.decision.entity.DecisionPriority;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service("esadeConflictResolver")
@RequiredArgsConstructor
@Slf4j
public class ConflictResolver {

    private final DecisionEngineProperties properties;

    public ConflictResolutionResult resolve(String ruleRecommendation, String aiRecommendation,
                                             DecisionPriority priority) {
        var cw = properties.getConflictWeights();

        if (aiRecommendation == null || aiRecommendation.isBlank()) {
            return ConflictResolutionResult.builder()
                    .decisionId("conflict-" + ruleRecommendation)
                    .ruleRecommendation(ruleRecommendation)
                    .aiRecommendation(null)
                    .conflictExists(false)
                    .ruleSelected(true)
                    .resolutionReason("No AI recommendation available; rule engine decision accepted")
                    .finalConfidence(calculateFinalConfidence(priority, true))
                    .build();
        }

        boolean conflict = !ruleRecommendation.equalsIgnoreCase(aiRecommendation.trim());
        boolean ruleSelected = true;

        String resolutionReason;
        if (conflict) {
            resolutionReason = buildConflictReason(ruleRecommendation, aiRecommendation, priority);
            log.info("Conflict detected: Rule='{}' vs AI='{}' - Engineering rule selected (priority={})",
                    ruleRecommendation, aiRecommendation, priority);
        } else {
            resolutionReason = "AI and Rule Engine agree on recommendation: " + ruleRecommendation;
        }

        double finalConfidence = calculateFinalConfidence(priority, conflict);

        return ConflictResolutionResult.builder()
                .decisionId("conflict-" + ruleRecommendation)
                .ruleRecommendation(ruleRecommendation)
                .aiRecommendation(aiRecommendation)
                .conflictExists(conflict)
                .ruleSelected(ruleSelected)
                .resolutionReason(resolutionReason)
                .finalConfidence(finalConfidence)
                .build();
    }

    private String buildConflictReason(String ruleRec, String aiRec, DecisionPriority priority) {
        var cw = properties.getConflictWeights();
        return String.format(
                "Conflict resolved: Engineering rule recommends '%s' (weight=%.0f%%), " +
                "AI recommends '%s' (weight=%.0f%%). " +
                "Engineering rule selected because: (1) Rules are the primary decision maker, " +
                "(2) Priority level is %s, " +
                "(3) Engineering rules are deterministic and verified. " +
                "AI recommendation recorded for reference.",
                ruleRec, cw.getEngineeringRuleWeight() * 100,
                aiRec, cw.getAiWeight() * 100,
                priority);
    }

    private double calculateFinalConfidence(DecisionPriority priority, boolean conflict) {
        var cw = properties.getConflictWeights();
        double baseConfidence = switch (priority) {
            case CRITICAL -> cw.getCriticalBase();
            case HIGH -> cw.getHighBase();
            case MEDIUM -> cw.getMediumBase();
            case LOW -> cw.getLowBase();
        };

        if (conflict) {
            baseConfidence *= cw.getConflictReduction();
        }

        return Math.round(baseConfidence * 100.0) / 100.0;
    }
}
