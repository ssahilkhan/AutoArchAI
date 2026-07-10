package com.autoarchai.decision.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DecisionDtoTest {

    @Test
    void shouldBuildArchitectureDecisionDto() {
        ArchitectureDecisionDto dto = ArchitectureDecisionDto.builder()
                .id(UUID.randomUUID())
                .decisionId("DEC-TEST-001")
                .decisionName("Horizontal Scaling")
                .reason("High user load")
                .confidence(0.85)
                .priority("HIGH")
                .status("PROPOSED")
                .version(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        assertNotNull(dto);
        assertEquals("DEC-TEST-001", dto.decisionId());
        assertEquals("Horizontal Scaling", dto.decisionName());
        assertEquals(0.85, dto.confidence());
    }

    @Test
    void shouldBuildDecisionRequest() {
        DecisionRequest req = DecisionRequest.builder()
                .decisionName("Test Decision")
                .requirements(List.of(
                        DecisionRequest.RequirementInput.builder()
                                .id("REQ-001")
                                .title("Handle users")
                                .description("System must handle 200k users")
                                .priority("HIGH")
                                .type("FUNCTIONAL")
                                .confidence(0.9)
                                .build()
                ))
                .businessRules(List.of("Rule 1", "Rule 2"))
                .aiObservations(List.of("AI recommends horizontal scaling"))
                .build();

        assertNotNull(req);
        assertEquals(1, req.getRequirements().size());
        assertEquals("REQ-001", req.getRequirements().getFirst().getId());
        assertEquals("Handle users", req.getRequirements().getFirst().getTitle());
    }

    @Test
    void shouldBuildDecisionExplanation() {
        DecisionExplanation explanation = DecisionExplanation.builder()
                .decisionId("DEC-TEST-001")
                .why("Because high user load")
                .evidence("Rule SCALE-HORIZONTAL matched")
                .tradeOffs(List.of("Cost", "Complexity"))
                .alternatives(List.of("Vertical scaling"))
                .confidence(0.85)
                .engineeringReferences(List.of("ARCH-MICROSERVICES"))
                .aiConsulted(true)
                .aiRecommendation("Horizontal scaling")
                .ruleAiAgreement(true)
                .build();

        assertNotNull(explanation);
        assertTrue(explanation.aiConsulted());
        assertTrue(explanation.ruleAiAgreement());
        assertEquals(2, explanation.tradeOffs().size());
    }

    @Test
    void shouldBuildDecisionCompareResult() {
        ArchitectureDecisionDto oldDto = ArchitectureDecisionDto.builder()
                .decisionId("DEC-001")
                .decisionName("Monolith")
                .confidence(0.5)
                .priority("LOW")
                .status("SUPERSEDED")
                .version(1)
                .build();

        ArchitectureDecisionDto newDto = ArchitectureDecisionDto.builder()
                .decisionId("DEC-001")
                .decisionName("Microservices")
                .confidence(0.85)
                .priority("HIGH")
                .status("PROPOSED")
                .version(2)
                .build();

        ArchitectureDecisionDto addedDto = ArchitectureDecisionDto.builder()
                .decisionId("DEC-002")
                .decisionName("New Decision")
                .confidence(0.9)
                .priority("HIGH")
                .status("PROPOSED")
                .version(1)
                .build();

        DecisionCompareResult result = DecisionCompareResult.builder()
                .added(List.of(addedDto))
                .removed(List.of())
                .modified(List.of(new DecisionCompareResult.ModifiedDecision("DEC-001", oldDto, newDto)))
                .olderVersion(1)
                .newerVersion(2)
                .build();

        assertNotNull(result);
        assertEquals(1, result.added().size());
        assertEquals(1, result.modified().size());
        assertEquals(2, result.newerVersion());
    }

    @Test
    void shouldBuildConflictResolutionResult() {
        ConflictResolutionResult result = ConflictResolutionResult.builder()
                .decisionId("conflict-test")
                .ruleRecommendation("horizontal_scaling")
                .aiRecommendation("vertical_scaling")
                .conflictExists(true)
                .ruleSelected(true)
                .resolutionReason("Engineering rules have higher priority")
                .finalConfidence(0.72)
                .build();

        assertNotNull(result);
        assertTrue(result.conflictExists());
        assertTrue(result.ruleSelected());
        assertEquals(0.72, result.finalConfidence());
    }

    @Test
    void shouldBuildRuleEvaluationResult() {
        RuleEvaluationResult result = RuleEvaluationResult.builder()
                .ruleId("SCALE-HORIZONTAL")
                .ruleGroup("scalability")
                .priority(100)
                .recommendation("horizontal_scaling")
                .rationale("High user load")
                .matched(true)
                .matchedOn("requirements.users")
                .build();

        assertNotNull(result);
        assertTrue(result.matched());
        assertEquals(100, result.priority());
    }

    @Test
    void shouldBuildEvaluationSummary() {
        var matched = List.of(
                RuleEvaluationResult.builder().ruleId("R1").matched(true).build(),
                RuleEvaluationResult.builder().ruleId("R2").matched(true).build()
        );
        var unmatched = List.of(
                RuleEvaluationResult.builder().ruleId("R3").matched(false).build()
        );

        RuleEvaluationResult.EvaluationSummary summary =
                new RuleEvaluationResult.EvaluationSummary(matched, unmatched, 3, 2);

        assertEquals(2, summary.matchedCount());
        assertEquals(3, summary.totalRulesEvaluated());
    }
}
