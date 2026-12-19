package com.autoarchai.reasoning.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class KnowledgeRequirementTest {

    @Test
    void shouldCreateKnowledgeRequirement() {
        KnowledgeRequirement req = KnowledgeRequirement.builder()
                .id(UUID.randomUUID())
                .requirementIdentifier("FR-001")
                .type("FUNCTIONAL")
                .title("User Login")
                .description("The system shall allow user login")
                .priority("HIGH")
                .relationships(List.of("USES"))
                .keywords(List.of("login", "authentication"))
                .confidence(0.95)
                .sectionNumber("3.1")
                .sectionTitle("Authentication")
                .build();

        assertNotNull(req);
        assertEquals("FR-001", req.requirementIdentifier());
        assertEquals(0.95, req.confidence());
        assertTrue(req.keywords().contains("login"));
    }

    @Test
    void shouldHandleRecordComponents() {
        UUID id = UUID.randomUUID();
        KnowledgeRequirement req = new KnowledgeRequirement(
                id, "FR-001", "FUNCTIONAL", "Title", "Desc",
                "HIGH", List.of(), List.of(), 0.9, "1.0", "Intro",
                null, List.of(), List.of()
        );

        assertEquals(id, req.id());
        assertEquals("FR-001", req.requirementIdentifier());
    }

}
