package com.autoarchai.model.engine;

import com.autoarchai.model.dto.ValidationResult;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.ElementType;
import com.autoarchai.model.entity.RelationshipType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ConsistencyEngineTest {

    private ConsistencyEngine engine;

    @BeforeEach
    void setUp() {
        engine = new ConsistencyEngine();
    }

    private ArchitectureElement createElement(ElementType type, String name) {
        return ArchitectureElement.builder()
                .id(UUID.randomUUID())
                .modelId(UUID.randomUUID())
                .elementType(type)
                .name(name)
                .description("Test " + name)
                .build();
    }

    private ArchitectureRelationship createRelationship(UUID sourceId, UUID targetId, RelationshipType type) {
        return ArchitectureRelationship.builder()
                .id(UUID.randomUUID())
                .modelId(UUID.randomUUID())
                .sourceElementId(sourceId)
                .targetElementId(targetId)
                .relationshipType(type)
                .isBidirectional(false)
                .build();
    }

    @Test
    void validModelReturnsNoErrors() {
        ArchitectureElement a = createElement(ElementType.SERVICE, "ServiceA");
        ArchitectureElement b = createElement(ElementType.DATABASE, "DB1");
        ArchitectureRelationship rel = createRelationship(a.getId(), b.getId(), RelationshipType.READS_FROM);
        ValidationResult result = engine.validate(List.of(a, b), List.of(rel));
        assertTrue(result.valid());
        assertEquals(0, result.errorCount());
    }

    @Test
    void orphanElementGeneratesWarning() {
        ArchitectureElement orphan = createElement(ElementType.SERVICE, "OrphanService");
        ValidationResult result = engine.validate(List.of(orphan), List.of());
        assertTrue(result.valid());
        assertTrue(result.warningCount() > 0);
    }

    @Test
    void circularDependencyGeneratesError() {
        ArchitectureElement a = createElement(ElementType.SERVICE, "ServiceA");
        ArchitectureElement b = createElement(ElementType.SERVICE, "ServiceB");
        ArchitectureRelationship r1 = createRelationship(a.getId(), b.getId(), RelationshipType.DEPENDS_ON);
        ArchitectureRelationship r2 = createRelationship(b.getId(), a.getId(), RelationshipType.DEPENDS_ON);
        ValidationResult result = engine.validate(List.of(a, b), List.of(r1, r2));
        assertFalse(result.valid());
        assertTrue(result.errorCount() > 0);
    }

    @Test
    void duplicateElementsGenerateWarnings() {
        ArchitectureElement a1 = createElement(ElementType.SERVICE, "DuplicateService");
        ArchitectureElement a2 = createElement(ElementType.SERVICE, "DuplicateService");
        ValidationResult result = engine.validate(List.of(a1, a2), List.of());
        assertTrue(result.warningCount() > 0);
    }

    @Test
    void invalidRelationshipSourceGeneratesError() {
        UUID fakeId = UUID.randomUUID();
        ArchitectureElement target = createElement(ElementType.DATABASE, "DB1");
        ArchitectureRelationship rel = createRelationship(fakeId, target.getId(), RelationshipType.READS_FROM);
        ValidationResult result = engine.validate(List.of(target), List.of(rel));
        assertFalse(result.valid());
    }

    @Test
    void invalidRelationshipTargetGeneratesError() {
        UUID fakeId = UUID.randomUUID();
        ArchitectureElement source = createElement(ElementType.SERVICE, "Service1");
        ArchitectureRelationship rel = createRelationship(source.getId(), fakeId, RelationshipType.READS_FROM);
        ValidationResult result = engine.validate(List.of(source), List.of(rel));
        assertFalse(result.valid());
    }

    @Test
    void emptyModelIsValid() {
        ValidationResult result = engine.validate(List.of(), List.of());
        assertTrue(result.valid());
    }

    @Test
    void databaseWithoutServiceGeneratesInfo() {
        ArchitectureElement db = createElement(ElementType.DATABASE, "PrimaryDB");
        ValidationResult result = engine.validate(List.of(db), List.of());
        assertTrue(result.infoCount() > 0);
    }
}
