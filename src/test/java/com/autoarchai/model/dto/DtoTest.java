package com.autoarchai.model.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DtoTest {

    @Test
    void architectureModelDtoRecordWorks() {
        ArchitectureModelDto dto = ArchitectureModelDto.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .modelName("Test Model")
                .description("Description")
                .version(1)
                .decisionVersion(1)
                .elementCount(5)
                .relationshipCount(3)
                .isValid(true)
                .validationErrorCount(0)
                .elements(List.of())
                .relationships(List.of())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        assertEquals("Test Model", dto.modelName());
        assertEquals(5, dto.elementCount());
        assertTrue(dto.isValid());
    }

    @Test
    void architectureElementDtoRecordWorks() {
        ArchitectureElementDto dto = ArchitectureElementDto.builder()
                .id(UUID.randomUUID())
                .elementType("SERVICE")
                .name("TestService")
                .description("Test")
                .build();
        assertEquals("SERVICE", dto.elementType());
        assertEquals("TestService", dto.name());
    }

    @Test
    void architectureRelationshipDtoRecordWorks() {
        UUID source = UUID.randomUUID();
        UUID target = UUID.randomUUID();
        ArchitectureRelationshipDto dto = ArchitectureRelationshipDto.builder()
                .id(UUID.randomUUID())
                .sourceElementId(source)
                .targetElementId(target)
                .relationshipType("DEPENDS_ON")
                .isBidirectional(false)
                .build();
        assertEquals(source, dto.sourceElementId());
        assertEquals("DEPENDS_ON", dto.relationshipType());
    }

    @Test
    void validationResultRecordWorks() {
        ValidationResult result = ValidationResult.builder()
                .valid(true)
                .errorCount(0)
                .warningCount(2)
                .infoCount(1)
                .issues(List.of())
                .build();
        assertTrue(result.valid());
        assertEquals(2, result.warningCount());
    }

    @Test
    void validationIssueRecordWorks() {
        ValidationIssue issue = ValidationIssue.builder()
                .severity("ERROR")
                .code("CIRCULAR_DEPENDENCY")
                .message("Cycle detected")
                .elementId(UUID.randomUUID())
                .build();
        assertEquals("ERROR", issue.severity());
        assertEquals("CIRCULAR_DEPENDENCY", issue.code());
    }

    @Test
    void serializedModelRecordWorks() {
        SerializedModel model = SerializedModel.builder()
                .formatVersion("1.0.0")
                .metadata(SerializedModelMetadata.builder()
                        .id(UUID.randomUUID())
                        .projectId(UUID.randomUUID())
                        .modelName("Test")
                        .version(1)
                        .elementCount(0)
                        .relationshipCount(0)
                        .isValid(true)
                        .build())
                .elements(List.of())
                .relationships(List.of())
                .build();
        assertEquals("1.0.0", model.formatVersion());
        assertEquals("Test", model.metadata().modelName());
    }

    @Test
    void architectureGraphDtoRecordWorks() {
        ArchitectureGraphDto graph = ArchitectureGraphDto.builder()
                .modelId(UUID.randomUUID())
                .nodes(List.of())
                .edges(List.of())
                .nodeCount(0)
                .edgeCount(0)
                .nodesByType(Map.of())
                .edgesByType(Map.of())
                .build();
        assertEquals(0, graph.nodeCount());
    }

    @Test
    void graphNodeDtoRecordWorks() {
        GraphNodeDto node = GraphNodeDto.builder()
                .id(UUID.randomUUID())
                .type("SERVICE")
                .name("A")
                .inDegree(1)
                .outDegree(2)
                .build();
        assertEquals(1, node.inDegree());
        assertEquals(2, node.outDegree());
    }

    @Test
    void graphEdgeDtoRecordWorks() {
        GraphEdgeDto edge = GraphEdgeDto.builder()
                .id(UUID.randomUUID())
                .sourceId(UUID.randomUUID())
                .targetId(UUID.randomUUID())
                .type("DEPENDS_ON")
                .bidirectional(false)
                .build();
        assertFalse(edge.bidirectional());
    }
}
