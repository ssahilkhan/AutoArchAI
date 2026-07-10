package com.autoarchai.decision.entity;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DecisionEntityTest {

    @Test
    void shouldBuildArchitectureDecision() {
        ArchitectureDecision decision = ArchitectureDecision.builder()
                .projectId(UUID.randomUUID())
                .decisionId("DEC-TEST-001")
                .decisionName("Horizontal Scaling")
                .reason("High user load requires horizontal scaling")
                .confidence(0.85)
                .priority(DecisionPriority.HIGH)
                .status(DecisionStatus.PROPOSED)
                .build();

        assertEquals("DEC-TEST-001", decision.getDecisionId());
        assertEquals("Horizontal Scaling", decision.getDecisionName());
        assertEquals(0.85, decision.getConfidence());
        assertEquals(DecisionPriority.HIGH, decision.getPriority());
        assertEquals(DecisionStatus.PROPOSED, decision.getStatus());
        assertEquals(1, decision.getVersion());
    }

    @Test
    void shouldSetSupersededBy() {
        UUID superseded = UUID.randomUUID();
        ArchitectureDecision decision = ArchitectureDecision.builder()
                .projectId(UUID.randomUUID())
                .decisionId("DEC-TEST-002")
                .decisionName("Monolith")
                .reason("Superseded by microservices")
                .confidence(0.5)
                .priority(DecisionPriority.LOW)
                .supersededBy(superseded)
                .status(DecisionStatus.SUPERSEDED)
                .build();

        assertEquals(superseded, decision.getSupersededBy());
        assertEquals(DecisionStatus.SUPERSEDED, decision.getStatus());
    }

    @Test
    void shouldBuildEngineeringRule() {
        EngineeringRule rule = EngineeringRule.builder()
                .ruleId("TEST-RULE-001")
                .ruleGroup("test")
                .priority(100)
                .conditionExpression("requirements.test == true")
                .recommendation("test_recommendation")
                .rationale("Test rationale")
                .enabled(true)
                .build();

        assertNotNull(rule);
        assertEquals("TEST-RULE-001", rule.getRuleId());
        assertTrue(rule.getEnabled());
    }

    @Test
    void shouldDisableRule() {
        EngineeringRule rule = EngineeringRule.builder()
                .ruleId("DISABLED-RULE")
                .ruleGroup("test")
                .priority(0)
                .conditionExpression("requirements.test == true")
                .recommendation("none")
                .enabled(false)
                .build();

        assertFalse(rule.getEnabled());
    }

    @Test
    void shouldBuildDecisionHistoryEntry() {
        DecisionHistoryEntry entry = DecisionHistoryEntry.builder()
                .decisionId("DEC-TEST-001")
                .projectId(UUID.randomUUID())
                .version(1)
                .snapshot("{\"test\": true}")
                .changeType(DecisionHistoryEntry.ChangeType.CREATED)
                .build();

        assertNotNull(entry);
        assertEquals("DEC-TEST-001", entry.getDecisionId());
        assertEquals(DecisionHistoryEntry.ChangeType.CREATED, entry.getChangeType());
    }

    @Test
    void shouldHaveAllEnumValues() {
        assertEquals(4, DecisionPriority.values().length);
        assertEquals(5, DecisionStatus.values().length);
        assertEquals(6, DecisionHistoryEntry.ChangeType.values().length);
    }
}
