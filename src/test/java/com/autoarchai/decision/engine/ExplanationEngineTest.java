package com.autoarchai.decision.engine;

import com.autoarchai.decision.entity.ArchitectureDecision;
import com.autoarchai.decision.entity.DecisionPriority;
import com.autoarchai.decision.entity.DecisionStatus;
import com.autoarchai.decision.knowledge.KnowledgeBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ExplanationEngineTest {

    private ExplanationEngine explanationEngine;
    private KnowledgeBase knowledgeBase;

    @BeforeEach
    void setUp() {
        explanationEngine = new ExplanationEngine();
        knowledgeBase = new KnowledgeBase();
        knowledgeBase.init();
    }

    @Test
    void shouldExplainDecision() {
        ArchitectureDecision decision = ArchitectureDecision.builder()
                .decisionId("DEC-TEST-HORIZONTAL_SCALING")
                .decisionName("Horizontal Scaling")
                .reason("Rule SCALE-HORIZONTAL matched: High user load")
                .supportingRequirements("REQ-001: Handle 200k users")
                .supportingRules("SCALE-HORIZONTAL: High user load requires horizontal scaling")
                .confidence(0.85)
                .priority(DecisionPriority.HIGH)
                .status(DecisionStatus.PROPOSED)
                .build();

        var explanation = explanationEngine.explain(decision, knowledgeBase);

        assertNotNull(explanation);
        assertEquals("DEC-TEST-HORIZONTAL_SCALING", explanation.decisionId());
        assertNotNull(explanation.why());
        assertTrue(explanation.why().contains("Horizontal Scaling"));
        assertNotNull(explanation.evidence());
        assertFalse(explanation.tradeOffs().isEmpty());
        assertNotNull(explanation.confidence());
        assertEquals(0.85, explanation.confidence());
        assertFalse(explanation.aiConsulted());
    }

    @Test
    void shouldIncludeAiReferenceWhenConsulted() {
        ArchitectureDecision decision = ArchitectureDecision.builder()
                .decisionId("DEC-TEST-DB")
                .decisionName("ACID Database")
                .reason("Rule DB-ACID matched")
                .supportingAiObservation("AI recommends ACID database for financial transactions")
                .confidence(0.9)
                .priority(DecisionPriority.CRITICAL)
                .status(DecisionStatus.PROPOSED)
                .build();

        var explanation = explanationEngine.explain(decision, knowledgeBase);

        assertTrue(explanation.aiConsulted());
        assertNotNull(explanation.aiRecommendation());
        assertTrue(explanation.ruleAiAgreement());
    }

    @Test
    void shouldDetectDisagreement() {
        ArchitectureDecision decision = ArchitectureDecision.builder()
                .decisionId("DEC-TEST-CONFLICT")
                .decisionName("Event Driven Architecture")
                .reason("Rule triggered")
                .supportingAiObservation("AI recommends layered architecture instead")
                .conflictResolutionNote("Conflict detected: Rule and AI disagree")
                .confidence(0.7)
                .priority(DecisionPriority.MEDIUM)
                .status(DecisionStatus.PROPOSED)
                .build();

        var explanation = explanationEngine.explain(decision, knowledgeBase);

        assertTrue(explanation.aiConsulted());
        assertFalse(explanation.ruleAiAgreement());
        assertFalse(explanation.alternatives().isEmpty());
    }

    @Test
    void shouldProvideEngineeringReferences() {
        ArchitectureDecision decision = ArchitectureDecision.builder()
                .decisionId("DEC-TEST-REF")
                .decisionName("Microservices Architecture")
                .reason("Multiple teams require independent deployment")
                .supportingRules("ARCH-MICROSERVICES: Multiple teams favor microservices")
                .confidence(0.85)
                .priority(DecisionPriority.HIGH)
                .status(DecisionStatus.ACCEPTED)
                .version(2)
                .build();

        var explanation = explanationEngine.explain(decision, knowledgeBase);

        assertFalse(explanation.engineeringReferences().isEmpty());
        assertTrue(explanation.engineeringReferences().stream()
                .anyMatch(r -> r.contains("ARCH-MICROSERVICES")));
        assertTrue(explanation.engineeringReferences().stream()
                .anyMatch(r -> r.contains("Version: 2")));
    }
}
