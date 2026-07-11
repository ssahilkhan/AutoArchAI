package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.RiskAssessmentDto;
import com.autoarchai.avce.entity.RiskCategory;
import com.autoarchai.avce.knowledge.ValidationKnowledgeBase;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ElementType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DefaultRiskAssessorTest {

    private ValidationKnowledgeBase knowledgeBase;
    private DefaultRiskAssessor assessor;

    @BeforeEach
    void setUp() {
        knowledgeBase = new ValidationKnowledgeBase();
        knowledgeBase.init();
        assessor = new DefaultRiskAssessor(knowledgeBase);
    }

    @Test
    void shouldReturnRisksForEmptyArchitecture() {
        List<RiskAssessmentDto> risks = assessor.assessRisks(List.of(), List.of());
        assertFalse(risks.isEmpty());
    }

    @Test
    void shouldDetectNoSecurityBoundary() {
        UUID modelId = UUID.randomUUID();
        List<ArchitectureElement> elements = List.of(
                ArchitectureElement.builder().id(UUID.randomUUID()).modelId(modelId)
                        .name("Service1").elementType(ElementType.SERVICE).build()
        );

        List<RiskAssessmentDto> risks = assessor.assessRisks(elements, List.of());
        boolean hasSecurityRisk = risks.stream()
                .anyMatch(r -> r.riskCategory() == RiskCategory.SECURITY);
        assertTrue(hasSecurityRisk);
    }

    @Test
    void shouldDetectNoCacheRisk() {
        List<RiskAssessmentDto> risks = assessor.assessRisks(List.of(), List.of());
        boolean hasPerformanceRisk = risks.stream()
                .anyMatch(r -> r.riskCategory() == RiskCategory.PERFORMANCE);
        assertTrue(hasPerformanceRisk);
    }

    @Test
    void shouldProduceNonNegativeScores() {
        List<RiskAssessmentDto> risks = assessor.assessRisks(List.of(), List.of());
        risks.forEach(risk -> {
            assertTrue(risk.riskScore() >= 0);
            assertTrue(risk.impact() >= 0);
            assertTrue(risk.likelihood() >= 0);
        });
    }

    @Test
    void shouldHaveMitigationForRisks() {
        List<RiskAssessmentDto> risks = assessor.assessRisks(List.of(), List.of());
        risks.forEach(risk -> assertNotNull(risk.mitigation()));
    }
}
