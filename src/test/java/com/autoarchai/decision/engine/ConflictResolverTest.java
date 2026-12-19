package com.autoarchai.decision.engine;

import com.autoarchai.decision.config.DecisionEngineProperties;
import com.autoarchai.decision.entity.DecisionPriority;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConflictResolverTest {

    private final DecisionEngineProperties properties = new DecisionEngineProperties();
    private final ConflictResolver resolver = new ConflictResolver(properties);

    @Test
    void shouldAcceptRuleWhenNoAiInput() {
        var result = resolver.resolve("horizontal_scaling", null, DecisionPriority.HIGH);
        assertFalse(result.conflictExists());
        assertTrue(result.ruleSelected());
        assertNotNull(result.resolutionReason());
    }

    @Test
    void shouldAcceptRuleWhenAiInputBlank() {
        var result = resolver.resolve("horizontal_scaling", "", DecisionPriority.HIGH);
        assertFalse(result.conflictExists());
        assertTrue(result.ruleSelected());
    }

    @Test
    void shouldDetectConflict() {
        var result = resolver.resolve("horizontal_scaling", "vertical_scaling", DecisionPriority.HIGH);
        assertTrue(result.conflictExists());
        assertTrue(result.ruleSelected());
        assertNotNull(result.resolutionReason());
        assertTrue(result.resolutionReason().contains("Conflict"));
    }

    @Test
    void shouldAgreeWhenSame() {
        var result = resolver.resolve("horizontal_scaling", "horizontal_scaling", DecisionPriority.CRITICAL);
        assertFalse(result.conflictExists());
        assertTrue(result.ruleSelected());
    }

    @Test
    void shouldHaveHigherConfidenceForCritical() {
        var conflictResult = resolver.resolve("horizontal_scaling", "vertical_scaling", DecisionPriority.CRITICAL);
        var noConflictResult = resolver.resolve("horizontal_scaling", "horizontal_scaling", DecisionPriority.CRITICAL);
        assertTrue(noConflictResult.finalConfidence() > conflictResult.finalConfidence());
    }

    @Test
    void shouldHaveHigherConfidenceForHigherPriority() {
        var critical = resolver.resolve("horizontal_scaling", null, DecisionPriority.CRITICAL);
        var low = resolver.resolve("horizontal_scaling", null, DecisionPriority.LOW);
        assertTrue(critical.finalConfidence() > low.finalConfidence());
    }

    @Test
    void shouldHandleCaseInsensitiveComparison() {
        var result = resolver.resolve("HORIZONTAL_SCALING", "Horizontal_Scaling", DecisionPriority.MEDIUM);
        assertFalse(result.conflictExists());
    }
}
