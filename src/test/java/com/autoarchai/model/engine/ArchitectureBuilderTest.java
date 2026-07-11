package com.autoarchai.model.engine;

import com.autoarchai.decision.entity.ArchitectureDecision;
import com.autoarchai.decision.entity.DecisionPriority;
import com.autoarchai.decision.entity.DecisionStatus;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.ElementType;
import com.autoarchai.model.graph.ArchitectureGraph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ArchitectureBuilderTest {

    private ArchitectureBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new ArchitectureBuilder(new com.fasterxml.jackson.databind.ObjectMapper());
    }

    private ArchitectureDecision createDecision(String name, String reason) {
        return ArchitectureDecision.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .decisionId("DEC-" + UUID.randomUUID().toString().substring(0, 8) + "-" + name.toUpperCase().replace(" ", "_"))
                .decisionName(name)
                .reason(reason)
                .confidence(0.85)
                .priority(DecisionPriority.HIGH)
                .status(DecisionStatus.PROPOSED)
                .version(1)
                .build();
    }

    @Test
    void buildWithEmptyDecisionsReturnsProjectElementOnly() {
        UUID projectId = UUID.randomUUID();
        ArchitectureBuilder.BuildResult result = builder.build(projectId, List.of());
        assertEquals(1, result.elementCount());
        assertEquals(ElementType.PROJECT, result.elements().getFirst().getElementType());
        assertEquals(0, result.relationshipCount());
    }

    @Test
    void buildWithMicroservicesDecisionCreatesServicesAndDatabase() {
        UUID projectId = UUID.randomUUID();
        ArchitectureDecision decision = createDecision("Microservices Architecture", "microservices_architecture with independent deployment");
        ArchitectureBuilder.BuildResult result = builder.build(projectId, List.of(decision));
        assertTrue(result.elementCount() > 1);
        assertTrue(result.relationshipCount() > 0);
        assertNotNull(result.graph());
    }

    @Test
    void buildWithDatabaseDecisionCreatesDatabaseElement() {
        UUID projectId = UUID.randomUUID();
        ArchitectureDecision decision = createDecision("Relational Database", "acid_database for strong consistency requirements");
        ArchitectureBuilder.BuildResult result = builder.build(projectId, List.of(decision));
        boolean hasDb = result.elements().stream()
                .anyMatch(e -> e.getElementType() == ElementType.DATABASE);
        assertTrue(hasDb, "Should create a DATABASE element");
    }

    @Test
    void buildWithEventDrivenDecisionCreatesMessageQueue() {
        UUID projectId = UUID.randomUUID();
        ArchitectureDecision decision = createDecision("Event Driven", "event_driven_architecture for async processing");
        ArchitectureBuilder.BuildResult result = builder.build(projectId, List.of(decision));
        boolean hasMq = result.elements().stream()
                .anyMatch(e -> e.getElementType() == ElementType.MESSAGE_QUEUE);
        assertTrue(hasMq, "Should create a MESSAGE_QUEUE element");
    }

    @Test
    void buildWithSecurityDecisionCreatesSecurityBoundary() {
        UUID projectId = UUID.randomUUID();
        ArchitectureDecision decision = createDecision("Security Layer", "oauth2_authentication with encryption_at_rest_and_in_transit");
        ArchitectureBuilder.BuildResult result = builder.build(projectId, List.of(decision));
        boolean hasSecurity = result.elements().stream()
                .anyMatch(e -> e.getElementType() == ElementType.SECURITY_BOUNDARY);
        assertTrue(hasSecurity, "Should create a SECURITY_BOUNDARY element");
    }

    @Test
    void buildWithLayeredDecisionCreatesModules() {
        UUID projectId = UUID.randomUUID();
        ArchitectureDecision decision = createDecision("Layered Architecture", "layered_architecture with presentation business and data layers");
        ArchitectureBuilder.BuildResult result = builder.build(projectId, List.of(decision));
        long moduleCount = result.elements().stream()
                .filter(e -> e.getElementType() == ElementType.MODULE)
                .count();
        assertTrue(moduleCount >= 3, "Layered architecture should create at least 3 modules");
    }

    @Test
    void buildGraphHasCorrectNodeAndEdgeCounts() {
        UUID projectId = UUID.randomUUID();
        ArchitectureDecision decision = createDecision("Cache Layer", "distributed_cache for read_heavy workload");
        ArchitectureBuilder.BuildResult result = builder.build(projectId, List.of(decision));
        ArchitectureGraph graph = result.graph();
        assertEquals(result.elementCount(), graph.getNodes().size());
        assertEquals(result.relationshipCount(), graph.getEdges().size());
        assertTrue(result.elementCount() > 0);
        assertTrue(result.relationshipCount() > 0);
    }

    @Test
    void buildWithMultipleDecisionsCreatesMultipleComponents() {
        UUID projectId = UUID.randomUUID();
        ArchitectureDecision d1 = createDecision("Microservices", "microservices_architecture");
        ArchitectureDecision d2 = createDecision("Database", "nosql_database for unstructured data");
        ArchitectureDecision d3 = createDecision("Cache", "distributed_cache");
        ArchitectureBuilder.BuildResult result = builder.build(projectId, List.of(d1, d2, d3));
        assertTrue(result.elementCount() > 3, "Multiple decisions should produce multiple elements");
    }

    @Test
    void buildWithUnknownDecisionCreatesGenericComponent() {
        UUID projectId = UUID.randomUUID();
        ArchitectureDecision decision = createDecision("Custom Decision", "some_unknown_pattern for testing");
        ArchitectureBuilder.BuildResult result = builder.build(projectId, List.of(decision));
        assertTrue(result.elementCount() >= 1);
    }
}
