package com.autoarchai.model.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityTest {

    @Test
    void elementTypeHasAllRequiredValues() {
        ElementType[] values = ElementType.values();
        assertEquals(19, values.length);
        assertNotNull(ElementType.PROJECT);
        assertNotNull(ElementType.SERVICE);
        assertNotNull(ElementType.DATABASE);
        assertNotNull(ElementType.SECURITY_BOUNDARY);
        assertNotNull(ElementType.MESSAGE_QUEUE);
        assertNotNull(ElementType.CACHE);
    }

    @Test
    void relationshipTypeHasAllRequiredValues() {
        RelationshipType[] values = RelationshipType.values();
        assertEquals(15, values.length);
        assertNotNull(RelationshipType.CONTAINS);
        assertNotNull(RelationshipType.DEPENDS_ON);
        assertNotNull(RelationshipType.READS_FROM);
        assertNotNull(RelationshipType.WRITES_TO);
        assertNotNull(RelationshipType.PUBLISHES);
        assertNotNull(RelationshipType.SUBSCRIBES);
        assertNotNull(RelationshipType.SECURES);
    }

    @Test
    void validationSeverityHasAllValues() {
        assertEquals(3, ValidationSeverity.values().length);
        assertNotNull(ValidationSeverity.ERROR);
        assertNotNull(ValidationSeverity.WARNING);
        assertNotNull(ValidationSeverity.INFO);
    }

    @Test
    void modelFormatHasJsonAndYaml() {
        assertEquals(2, ModelFormat.values().length);
        assertNotNull(ModelFormat.JSON);
        assertNotNull(ModelFormat.YAML);
    }

    @Test
    void architectureModelBuilderCreatesValidInstance() {
        ArchitectureModel model = ArchitectureModel.builder()
                .id(java.util.UUID.randomUUID())
                .projectId(java.util.UUID.randomUUID())
                .modelName("Test")
                .version(1)
                .elementCount(0)
                .relationshipCount(0)
                .isValid(true)
                .validationErrorCount(0)
                .build();
        assertEquals("Test", model.getModelName());
        assertEquals(1, model.getVersion());
        assertTrue(model.getIsValid());
    }

    @Test
    void architectureElementBuilderCreatesValidInstance() {
        ArchitectureElement element = ArchitectureElement.builder()
                .id(java.util.UUID.randomUUID())
                .modelId(java.util.UUID.randomUUID())
                .elementType(ElementType.SERVICE)
                .name("TestService")
                .description("A test service")
                .build();
        assertEquals(ElementType.SERVICE, element.getElementType());
        assertEquals("TestService", element.getName());
    }

    @Test
    void architectureRelationshipBuilderCreatesValidInstance() {
        ArchitectureRelationship rel = ArchitectureRelationship.builder()
                .id(java.util.UUID.randomUUID())
                .modelId(java.util.UUID.randomUUID())
                .sourceElementId(java.util.UUID.randomUUID())
                .targetElementId(java.util.UUID.randomUUID())
                .relationshipType(RelationshipType.DEPENDS_ON)
                .isBidirectional(false)
                .build();
        assertEquals(RelationshipType.DEPENDS_ON, rel.getRelationshipType());
        assertFalse(rel.getIsBidirectional());
    }
}
