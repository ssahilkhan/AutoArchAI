package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.ComplianceScoreDto;
import com.autoarchai.avce.entity.CompliancePrinciple;
import com.autoarchai.avce.knowledge.ValidationKnowledgeBase;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.ElementType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DefaultComplianceEngineTest {

    private ValidationKnowledgeBase knowledgeBase;
    private DefaultComplianceEngine engine;

    @BeforeEach
    void setUp() {
        knowledgeBase = new ValidationKnowledgeBase();
        knowledgeBase.init();
        engine = new DefaultComplianceEngine(knowledgeBase);
    }

    @Test
    void shouldEvaluateAllPrinciples() {
        List<ComplianceScoreDto> scores = engine.evaluateCompliance(List.of(), List.of());
        assertEquals(CompliancePrinciple.values().length, scores.size());
    }

    @Test
    void shouldReturnValidScores() {
        List<ComplianceScoreDto> scores = engine.evaluateCompliance(List.of(), List.of());
        scores.forEach(score -> {
            assertTrue(score.score() >= 0);
            assertTrue(score.score() <= 100);
        });
    }

    @Test
    void shouldReturnScoreForCleanArchitecture() {
        UUID modelId = UUID.randomUUID();
        List<ArchitectureElement> elements = List.of(
                createElement(modelId, "Entity1", ElementType.ENTITY),
                createElement(modelId, "Service1", ElementType.SERVICE),
                createElement(modelId, "Controller1", ElementType.CONTROLLER),
                createElement(modelId, "Repo1", ElementType.REPOSITORY)
        );

        ComplianceScoreDto score = engine.evaluatePrinciple(CompliancePrinciple.CLEAN_ARCHITECTURE, elements, List.of());
        assertNotNull(score);
        assertEquals(CompliancePrinciple.CLEAN_ARCHITECTURE, score.principle());
        assertTrue(score.score() >= 0);
        assertTrue(score.score() <= 100);
    }

    @Test
    void shouldReturnScoreForSRP() {
        ComplianceScoreDto score = engine.evaluatePrinciple(CompliancePrinciple.SINGLE_RESPONSIBILITY, List.of(), List.of());
        assertNotNull(score);
        assertEquals(CompliancePrinciple.SINGLE_RESPONSIBILITY, score.principle());
    }

    private ArchitectureElement createElement(UUID modelId, String name, ElementType type) {
        return ArchitectureElement.builder()
                .id(UUID.randomUUID())
                .modelId(modelId)
                .name(name)
                .elementType(type)
                .description("Test element")
                .build();
    }
}
