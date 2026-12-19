package com.autoarchai.avce.engine;

import com.autoarchai.avce.config.ValidationEngineProperties;
import com.autoarchai.avce.dto.ComplianceFindingDto;
import com.autoarchai.avce.dto.ComplianceScoreDto;
import com.autoarchai.avce.entity.CompliancePrinciple;
import com.autoarchai.avce.entity.RuleCategory;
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
    private ValidationEngineProperties properties;
    private DefaultComplianceEngine engine;

    @BeforeEach
    void setUp() {
        knowledgeBase = new ValidationKnowledgeBase();
        knowledgeBase.init();
        properties = new ValidationEngineProperties();
        engine = new DefaultComplianceEngine(knowledgeBase, properties);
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

    @Test
    void shouldReturnFindingsInScore() {
        UUID modelId = UUID.randomUUID();
        List<ArchitectureElement> elements = List.of(
                createElement(modelId, "Service1", ElementType.SERVICE),
                createElement(modelId, "Service2", ElementType.SERVICE),
                createElement(modelId, "Service3", ElementType.SERVICE),
                createElement(modelId, "Service4", ElementType.SERVICE),
                createElement(modelId, "Service5", ElementType.SERVICE)
        );

        ComplianceScoreDto score = engine.evaluatePrinciple(CompliancePrinciple.SINGLE_RESPONSIBILITY, elements, List.of());
        assertNotNull(score.findings());
        assertNotNull(score.metrics());
    }

    @Test
    void shouldReturnMetricsInScore() {
        ComplianceScoreDto score = engine.evaluatePrinciple(CompliancePrinciple.DRY, List.of(), List.of());
        assertNotNull(score.metrics());
        assertTrue(score.metrics().rulesEvaluated() >= 0);
        assertTrue(score.metrics().validationCoverage() >= 0);
        assertTrue(score.metrics().validationCoverage() <= 100);
    }

    @Test
    void shouldDetectSRPViolation() {
        UUID modelId = UUID.randomUUID();
        List<ArchitectureElement> elements = List.of(
                createElement(modelId, "S1", ElementType.SERVICE),
                createElement(modelId, "S2", ElementType.SERVICE),
                createElement(modelId, "S3", ElementType.SERVICE),
                createElement(modelId, "S4", ElementType.SERVICE),
                createElement(modelId, "E1", ElementType.ENTITY)
        );

        ComplianceScoreDto score = engine.evaluatePrinciple(CompliancePrinciple.SINGLE_RESPONSIBILITY, elements, List.of());
        assertNotNull(score);
        assertFalse(score.findings().isEmpty(), "Should detect SRP violation when SERVICE dominates");
        assertEquals("SRP-001", score.findings().get(0).ruleId());
    }

    @Test
    void shouldDetectDRYViolation() {
        UUID modelId = UUID.randomUUID();
        List<ArchitectureElement> elements = List.of(
                createElement(modelId, "UserService", ElementType.SERVICE),
                createElement(modelId, "UserService", ElementType.CONTROLLER)
        );

        ComplianceScoreDto score = engine.evaluatePrinciple(CompliancePrinciple.DRY, elements, List.of());
        assertNotNull(score);
        assertFalse(score.findings().isEmpty(), "Should detect DRY violation with duplicate names");
        assertEquals("DRY-001", score.findings().get(0).ruleId());
    }

    @Test
    void shouldPopulateRuleCategoryOnSRPFinding() {
        UUID modelId = UUID.randomUUID();
        List<ArchitectureElement> elements = List.of(
                createElement(modelId, "S1", ElementType.SERVICE),
                createElement(modelId, "S2", ElementType.SERVICE),
                createElement(modelId, "S3", ElementType.SERVICE),
                createElement(modelId, "S4", ElementType.SERVICE),
                createElement(modelId, "E1", ElementType.ENTITY)
        );

        ComplianceScoreDto score = engine.evaluatePrinciple(CompliancePrinciple.SINGLE_RESPONSIBILITY, elements, List.of());
        List<ComplianceFindingDto> srpFindings = score.findings().stream()
                .filter(f -> "SRP-001".equals(f.ruleId()))
                .toList();
        assertFalse(srpFindings.isEmpty());
        assertEquals(RuleCategory.ARCHITECTURE, srpFindings.get(0).ruleCategory());
    }

    @Test
    void shouldPopulateRuleCategoryOnDRYFinding() {
        UUID modelId = UUID.randomUUID();
        List<ArchitectureElement> elements = List.of(
                createElement(modelId, "UserService", ElementType.SERVICE),
                createElement(modelId, "UserService", ElementType.CONTROLLER)
        );

        ComplianceScoreDto score = engine.evaluatePrinciple(CompliancePrinciple.DRY, elements, List.of());
        List<ComplianceFindingDto> dryFindings = score.findings().stream()
                .filter(f -> "DRY-001".equals(f.ruleId()))
                .toList();
        assertFalse(dryFindings.isEmpty());
        assertEquals(RuleCategory.MAINTAINABILITY, dryFindings.get(0).ruleCategory());
    }

    @Test
    void shouldPopulateRuleCategoryOnKISSFinding() {
        UUID modelId = UUID.randomUUID();
        ArchitectureElement source = createElement(modelId, "Controller1", ElementType.CONTROLLER);
        List<ArchitectureElement> elements = new java.util.ArrayList<>();
        elements.add(source);
        for (int i = 0; i < 10; i++) {
            elements.add(createElement(modelId, "Dep" + i, ElementType.SERVICE));
        }

        List<ArchitectureRelationship> relationships = new java.util.ArrayList<>();
        for (ArchitectureElement element : elements) {
            if (element.getName().startsWith("Dep")) {
                relationships.add(ArchitectureRelationship.builder()
                        .id(UUID.randomUUID())
                        .modelId(modelId)
                        .sourceElementId(source.getId())
                        .targetElementId(element.getId())
                        .relationshipType(com.autoarchai.model.entity.RelationshipType.DEPENDS_ON)
                        .build());
            }
        }

        ComplianceScoreDto score = engine.evaluatePrinciple(CompliancePrinciple.KISS, elements, relationships);
        List<ComplianceFindingDto> kissFindings = score.findings().stream()
                .filter(f -> "KISS-001".equals(f.ruleId()))
                .toList();
        assertFalse(kissFindings.isEmpty());
        assertEquals(RuleCategory.MAINTAINABILITY, kissFindings.get(0).ruleCategory());
    }

    @Test
    void shouldSetDefaultRuleCategoryWhenNotFound() {
        ComplianceScoreDto score = engine.evaluatePrinciple(CompliancePrinciple.LISKOV_SUBSTITUTION, List.of(), List.of());
        assertNotNull(score);
        if (!score.findings().isEmpty()) {
            for (ComplianceFindingDto finding : score.findings()) {
                assertNotNull(finding.ruleCategory(), "Finding should always have a ruleCategory");
            }
        }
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
