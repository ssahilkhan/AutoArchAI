package com.autoarchai.decision.engine;

import com.autoarchai.decision.dto.ConflictResolutionResult;
import com.autoarchai.decision.entity.DecisionPriority;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ConflictResolver {

    private static final double ENGINEERING_RULE_WEIGHT = 0.7;
    private static final double AI_WEIGHT = 0.3;

    public ConflictResolutionResult resolve(String ruleRecommendation, String aiRecommendation,
                                             DecisionPriority priority) {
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
        return String.format(
                "Conflict resolved: Engineering rule recommends '%s' (weight=%.0f%%), " +
                "AI recommends '%s' (weight=%.0f%%). " +
                "Engineering rule selected because: (1) Rules are the primary decision maker, " +
                "(2) Priority level is %s, " +
                "(3) Engineering rules are deterministic and verified. " +
                "AI recommendation recorded for reference.",
                ruleRec, ENGINEERING_RULE_WEIGHT * 100,
                aiRec, AI_WEIGHT * 100,
                priority);
    }

    private double calculateFinalConfidence(DecisionPriority priority, boolean conflict) {
        double baseConfidence = switch (priority) {
            case CRITICAL -> 0.95;
            case HIGH -> 0.85;
            case MEDIUM -> 0.70;
            case LOW -> 0.55;
        };

        if (conflict) {
            baseConfidence *= 0.85;
        }

        return Math.round(baseConfidence * 100.0) / 100.0;
    }
}
