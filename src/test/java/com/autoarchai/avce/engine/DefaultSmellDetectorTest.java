package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.ArchitectureSmellDto;
import com.autoarchai.avce.entity.SmellType;
import com.autoarchai.avce.knowledge.ValidationKnowledgeBase;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.ElementType;
import com.autoarchai.model.entity.RelationshipType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DefaultSmellDetectorTest {

    private ValidationKnowledgeBase knowledgeBase;
    private DefaultSmellDetector detector;

    @BeforeEach
    void setUp() {
        knowledgeBase = new ValidationKnowledgeBase();
        knowledgeBase.init();
        detector = new DefaultSmellDetector(knowledgeBase);
    }

    @Test
    void shouldReturnNoSmellsForEmptyArchitecture() {
        List<ArchitectureSmellDto> smells = detector.detectSmells(List.of(), List.of());
        assertTrue(smells.isEmpty());
    }

    @Test
    void shouldDetectOrphanComponent() {
        UUID modelId = UUID.randomUUID();
        ArchitectureElement orphan = createElement(modelId, "OrphanService", ElementType.SERVICE);
        ArchitectureElement connected = createElement(modelId, "ConnectedService", ElementType.SERVICE);
        ArchitectureElement target = createElement(modelId, "TargetService", ElementType.SERVICE);

        ArchitectureRelationship rel = createRelationship(modelId, connected.getId(), target.getId(), RelationshipType.DEPENDS_ON);

        List<ArchitectureSmellDto> smells = detector.detectSmells(
                List.of(orphan, connected, target), List.of(rel));

        boolean hasOrphan = smells.stream()
                .anyMatch(s -> s.smellType() == SmellType.ORPHAN_COMPONENT && s.componentName().equals("OrphanService"));
        assertTrue(hasOrphan);
    }

    @Test
    void shouldDetectCircularDependency() {
        UUID modelId = UUID.randomUUID();
        ArchitectureElement a = createElement(modelId, "A", ElementType.SERVICE);
        ArchitectureElement b = createElement(modelId, "B", ElementType.SERVICE);

        ArchitectureRelationship ab = createRelationship(modelId, a.getId(), b.getId(), RelationshipType.DEPENDS_ON);
        ArchitectureRelationship ba = createRelationship(modelId, b.getId(), a.getId(), RelationshipType.DEPENDS_ON);

        List<ArchitectureSmellDto> smells = detector.detectSmells(
                List.of(a, b), List.of(ab, ba));

        boolean hasCircular = smells.stream()
                .anyMatch(s -> s.smellType() == SmellType.CIRCULAR_DEPENDENCY);
        assertTrue(hasCircular);
    }

    @Test
    void shouldDetectHighCoupling() {
        UUID modelId = UUID.randomUUID();
        ArchitectureElement hub = createElement(modelId, "Hub", ElementType.SERVICE);
        List<ArchitectureElement> targets = new ArrayList<>();
        List<ArchitectureRelationship> rels = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            ArchitectureElement target = createElement(modelId, "Target" + i, ElementType.SERVICE);
            targets.add(target);
            rels.add(createRelationship(modelId, hub.getId(), target.getId(), RelationshipType.DEPENDS_ON));
        }

        List<ArchitectureElement> allElements = new ArrayList<>(targets);
        allElements.add(hub);

        List<ArchitectureSmellDto> smells = detector.detectSmells(allElements, rels);

        boolean hasHighCoupling = smells.stream()
                .anyMatch(s -> s.smellType() == SmellType.HIGH_COUPLING && s.componentName().equals("Hub"));
        assertTrue(hasHighCoupling);
    }

    @Test
    void shouldDetectImproperDatabaseAccess() {
        UUID modelId = UUID.randomUUID();
        ArchitectureElement service = createElement(modelId, "UserService", ElementType.SERVICE);
        ArchitectureElement db = createElement(modelId, "UserDB", ElementType.DATABASE);

        ArchitectureRelationship access = createRelationship(modelId, service.getId(), db.getId(), RelationshipType.READS_FROM);

        List<ArchitectureSmellDto> smells = detector.detectSmells(
                List.of(service, db), List.of(access));

        boolean hasImproperAccess = smells.stream()
                .anyMatch(s -> s.smellType() == SmellType.IMPROPER_DATABASE_ACCESS);
        assertTrue(hasImproperAccess);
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

    private ArchitectureRelationship createRelationship(UUID modelId, UUID sourceId, UUID targetId, RelationshipType type) {
        return ArchitectureRelationship.builder()
                .id(UUID.randomUUID())
                .modelId(modelId)
                .sourceElementId(sourceId)
                .targetElementId(targetId)
                .relationshipType(type)
                .description("Test relationship")
                .build();
    }
}
