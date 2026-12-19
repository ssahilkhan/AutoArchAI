package com.autoarchai.decision.engine;

import com.autoarchai.decision.repository.EngineeringRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RuleEngineTest {

    @Mock
    private EngineeringRuleRepository ruleRepository;

    private RuleEngine ruleEngine;

    @BeforeEach
    void setUp() {
        when(ruleRepository.findByEnabledTrueOrderByPriorityDesc()).thenReturn(List.of());
        ruleEngine = new RuleEngine(ruleRepository, new org.springframework.core.io.ClassPathResource("rules/engineering-rules.yml"));
    }

    @Test
    void shouldEvaluateSimpleComparison() {
        Map<String, Object> context = createContext("requirements", Map.of("users", 200000L));
        var result = ruleEngine.evaluateSimpleCondition("requirements.users > 100000", context);
        assertTrue(result);
    }

    @Test
    void shouldEvaluateSimpleComparisonFalse() {
        Map<String, Object> context = createContext("requirements", Map.of("users", 1000L));
        var result = ruleEngine.evaluateSimpleCondition("requirements.users > 100000", context);
        assertFalse(result);
    }

    @Test
    void shouldEvaluateEquality() {
        Map<String, Object> context = createContext("requirements", Map.of("high_availability", true));
        var result = ruleEngine.evaluateSimpleCondition("requirements.high_availability == true", context);
        assertTrue(result);
    }

    @Test
    void shouldEvaluateFalseEquality() {
        Map<String, Object> context = createContext("requirements", Map.of("high_availability", false));
        var result = ruleEngine.evaluateSimpleCondition("requirements.high_availability == true", context);
        assertFalse(result);
    }

    @Test
    void shouldEvaluateGreaterThanOrEqual() {
        Map<String, Object> context = createContext("requirements", Map.of("users", 10000L));
        var result = ruleEngine.evaluateSimpleCondition("requirements.users >= 10000", context);
        assertTrue(result);
    }

    @Test
    void shouldEvaluateLessThan() {
        Map<String, Object> context = createContext("requirements", Map.of("users", 1000L));
        var result = ruleEngine.evaluateSimpleCondition("requirements.users < 10000", context);
        assertTrue(result);
    }

    @Test
    void shouldEvaluateNotEqual() {
        Map<String, Object> context = createContext("requirements", Map.of("users", 1000L));
        var result = ruleEngine.evaluateSimpleCondition("requirements.users != 0", context);
        assertTrue(result);
    }

    @Test
    void shouldEvaluateLogicalOr() {
        Map<String, Object> context = createContext("requirements", Map.of("users", 50L));
        var result = ruleEngine.evaluateCondition("requirements.users > 100000 || requirements.concurrent_users > 10000", context);
        assertFalse(result);
    }

    @Test
    void shouldEvaluateLogicalOrTrue() {
        Map<String, Object> context = createContext("requirements", Map.of("users", 200000L));
        var result = ruleEngine.evaluateCondition("requirements.users > 100000 || requirements.concurrent_users > 10000", context);
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseForUnknown() {
        var result = ruleEngine.evaluateSimpleCondition("requirements.unknown == true",
                createContext("requirements", Map.of()));
        assertFalse(result);
    }

    @Test
    void shouldResolveNestedContext() {
        Map<String, Object> context = createContext("requirements",
                Map.of("name", "test"));
        Object value = ruleEngine.resolveValue("requirements.name", context);
        assertEquals("test", value.toString());
    }

    @Test
    void shouldReturnNullForMissingField() {
        Map<String, Object> context = createContext("requirements", Map.of());
        Object value = ruleEngine.resolveValue("requirements.nonexistent", context);
        assertNull(value);
    }

    private Map<String, Object> createContext(String key, Map<String, Object> inner) {
        return Map.of(key, inner);
    }
}
