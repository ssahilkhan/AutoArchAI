package com.autoarchai.decision.engine;

import com.autoarchai.decision.config.DecisionEngineProperties;
import com.autoarchai.decision.dto.DecisionRequest;
import com.autoarchai.decision.knowledge.KnowledgeBase;
import com.autoarchai.decision.repository.ArchitectureDecisionRepository;
import com.autoarchai.decision.repository.DecisionHistoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DecisionEngineTest {

    @Mock
    private ArchitectureDecisionRepository decisionRepository;

    @Mock
    private DecisionHistoryRepository historyRepository;

    @InjectMocks
    private DefaultDecisionEngine decisionEngine;

    private KnowledgeBase knowledgeBase;

    @BeforeEach
    void setUp() {
        knowledgeBase = new KnowledgeBase();
        knowledgeBase.init();
        var decisionProps = new DecisionEngineProperties();
        var conflictResolver = new ConflictResolver(decisionProps);
        var explanationEngine = new ExplanationEngine();
        var ruleEngine = new RuleEngine(null, new org.springframework.core.io.ClassPathResource("rules/engineering-rules.yml")) {
            @Override
            java.util.List<com.autoarchai.decision.dto.RuleDefinition> getAllActiveRules() {
                return java.util.List.of();
            }
        };

        ReflectionTestUtils.setField(decisionEngine, "knowledgeBase", knowledgeBase);
        ReflectionTestUtils.setField(decisionEngine, "conflictResolver", conflictResolver);
        ReflectionTestUtils.setField(decisionEngine, "explanationEngine", explanationEngine);
        ReflectionTestUtils.setField(decisionEngine, "ruleEngine", ruleEngine);
        ReflectionTestUtils.setField(decisionEngine, "objectMapper", new ObjectMapper());
        ReflectionTestUtils.setField(decisionEngine, "properties", new DecisionEngineProperties());
    }

    @Test
    void shouldBuildContextFromRequest() {
        DecisionRequest req = DecisionRequest.builder()
                .decisionName("Test")
                .requirements(List.of(
                        DecisionRequest.RequirementInput.builder()
                                .id("REQ-001")
                                .description("Financial transaction processing requires high availability")
                                .priority("HIGH")
                                .build()
                ))
                .businessRules(List.of("Independent deployment", "Auto-scaling"))
                .context(Map.of("users", "50000"))
                .build();

        assertNotNull(req);
        assertEquals("Test", req.getDecisionName());
        assertEquals(1, req.getRequirements().size());
        assertEquals("REQ-001", req.getRequirements().getFirst().getId());
    }

    @Test
    void shouldHandleEmptyRequirements() {
        DecisionRequest req = DecisionRequest.builder()
                .decisionName("Empty Test")
                .requirements(List.of())
                .build();

        assertNotNull(req);
        assertTrue(req.getRequirements().isEmpty());
    }

    @Test
    void shouldHandleNullOptionalFields() {
        DecisionRequest req = DecisionRequest.builder()
                .decisionName("Minimal")
                .build();

        assertNull(req.getRequirements());
        assertNull(req.getBusinessRules());
        assertNull(req.getAiObservations());
    }
}
