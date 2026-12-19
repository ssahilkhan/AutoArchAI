package com.autoarchai.model.engine;

import com.autoarchai.model.dto.SerializedModel;
import com.autoarchai.model.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ModelSerializerTest {

    private ModelSerializer serializer;

    @BeforeEach
    void setUp() {
        com.fasterxml.jackson.databind.ObjectMapper jsonMapper = new com.fasterxml.jackson.databind.ObjectMapper();
        jsonMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        jsonMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        com.fasterxml.jackson.databind.ObjectMapper yamlMapper = new com.fasterxml.jackson.databind.ObjectMapper(
                new com.fasterxml.jackson.dataformat.yaml.YAMLFactory());
        yamlMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        yamlMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        serializer = new ModelSerializer(jsonMapper, yamlMapper);
    }

    private ArchitectureModel createModel() {
        return ArchitectureModel.builder()
                .id(UUID.randomUUID())
                .projectId(UUID.randomUUID())
                .modelName("Test Model")
                .description("Test description")
                .version(1)
                .decisionVersion(1)
                .elementCount(2)
                .relationshipCount(1)
                .isValid(true)
                .validationErrorCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void serializeModelToJsonAndBack() {
        ArchitectureModel model = createModel();
        ArchitectureElement elem = ArchitectureElement.builder()
                .id(UUID.randomUUID())
                .modelId(model.getId())
                .elementType(ElementType.SERVICE)
                .name("TestService")
                .description("A test service")
                .createdAt(LocalDateTime.now())
                .build();
        ArchitectureRelationship rel = ArchitectureRelationship.builder()
                .id(UUID.randomUUID())
                .modelId(model.getId())
                .sourceElementId(elem.getId())
                .targetElementId(UUID.randomUUID())
                .relationshipType(RelationshipType.DEPENDS_ON)
                .isBidirectional(false)
                .createdAt(LocalDateTime.now())
                .build();

        SerializedModel serialized = serializer.serialize(model, List.of(elem), List.of(rel));
        String json = serializer.toJson(serialized);
        assertNotNull(json);
        assertTrue(json.contains("TestService"));
        assertTrue(json.contains("DEPENDS_ON"));

        SerializedModel deserialized = serializer.fromJson(json);
        assertEquals(serialized.metadata().modelName(), deserialized.metadata().modelName());
        assertEquals(1, deserialized.elements().size());
        assertEquals(1, deserialized.relationships().size());
    }

    @Test
    void serializeModelToYamlAndBack() {
        ArchitectureModel model = createModel();
        ArchitectureElement elem = ArchitectureElement.builder()
                .id(UUID.randomUUID())
                .modelId(model.getId())
                .elementType(ElementType.DATABASE)
                .name("PrimaryDB")
                .description("Main database")
                .createdAt(LocalDateTime.now())
                .build();

        SerializedModel serialized = serializer.serialize(model, List.of(elem), List.of());
        String yaml = serializer.toYaml(serialized);
        assertNotNull(yaml);
        assertTrue(yaml.contains("PrimaryDB"));

        SerializedModel deserialized = serializer.fromYaml(yaml);
        assertEquals("Test Model", deserialized.metadata().modelName());
        assertEquals(1, deserialized.elements().size());
    }

    @Test
    void deserializeJsonReturnsCorrectFormat() {
        String json = """
                {
                  "formatVersion": "1.0.0",
                  "metadata": {
                    "id": "550e8400-e29b-41d4-a716-446655440000",
                    "projectId": "550e8400-e29b-41d4-a716-446655440001",
                    "modelName": "Imported Model",
                    "description": "Test import",
                    "version": 1,
                    "elementCount": 1,
                    "relationshipCount": 0,
                    "isValid": true
                  },
                  "elements": [],
                  "relationships": []
                }
                """;
        SerializedModel result = serializer.fromJson(json);
        assertEquals("Imported Model", result.metadata().modelName());
    }
}
