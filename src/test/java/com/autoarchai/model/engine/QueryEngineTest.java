package com.autoarchai.model.engine;

import com.autoarchai.model.dto.ArchitectureElementDto;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.ElementType;
import com.autoarchai.model.entity.RelationshipType;
import com.autoarchai.model.graph.ArchitectureGraph;
import com.autoarchai.model.graph.GraphEdge;
import com.autoarchai.model.graph.GraphNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class QueryEngineTest {

    private QueryEngine queryEngine;

    @BeforeEach
    void setUp() {
        queryEngine = new QueryEngine();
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

    @Test
    void findByTypeReturnsMatchingElements() {
        ArchitectureElement s1 = createElement(ElementType.SERVICE, "Service1");
        ArchitectureElement s2 = createElement(ElementType.SERVICE, "Service2");
        ArchitectureElement db = createElement(ElementType.DATABASE, "DB1");
        List<ArchitectureElementDto> services = queryEngine.findByType(List.of(s1, s2, db), "SERVICE");
        assertEquals(2, services.size());
    }

    @Test
    void findByNameReturnsMatchingElements() {
        ArchitectureElement e1 = createElement(ElementType.SERVICE, "UserService");
        ArchitectureElement e2 = createElement(ElementType.SERVICE, "OrderService");
        ArchitectureElement e3 = createElement(ElementType.DATABASE, "UserDB");
        List<ArchitectureElementDto> results = queryEngine.findByName(List.of(e1, e2, e3), "User");
        assertEquals(2, results.size());
    }

    @Test
    void findByTypeReturnsEmptyForNoMatch() {
        ArchitectureElement db = createElement(ElementType.DATABASE, "DB1");
        List<ArchitectureElementDto> results = queryEngine.findByType(List.of(db), "SERVICE");
        assertTrue(results.isEmpty());
    }

    @Test
    void countByTypeReturnsCorrectCounts() {
        ArchitectureElement s1 = createElement(ElementType.SERVICE, "S1");
        ArchitectureElement s2 = createElement(ElementType.SERVICE, "S2");
        ArchitectureElement db = createElement(ElementType.DATABASE, "DB1");
        Map<String, Integer> counts = queryEngine.countByType(List.of(s1, s2, db));
        assertEquals(2, counts.get("SERVICE"));
        assertEquals(1, counts.get("DATABASE"));
    }

    @Test
    void findDependenciesReturnsTransitiveDeps() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();
        ArchitectureGraph graph = ArchitectureGraph.empty();
        graph.addNode(GraphNode.builder().id(a).type("SERVICE").name("A").build());
        graph.addNode(GraphNode.builder().id(b).type("SERVICE").name("B").build());
        graph.addNode(GraphNode.builder().id(c).type("DATABASE").name("C").build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(a).targetId(b).type("DEPENDS_ON").isBidirectional(false).build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(b).targetId(c).type("READS_FROM").isBidirectional(false).build());

        ArchitectureElement eA = createElement(ElementType.SERVICE, "A");
        eA.setId(a);
        ArchitectureElement eB = createElement(ElementType.SERVICE, "B");
        eB.setId(b);
        ArchitectureElement eC = createElement(ElementType.DATABASE, "C");
        eC.setId(c);

        List<ArchitectureElementDto> deps = queryEngine.findDependencies(graph, a, List.of(eA, eB, eC));
        assertEquals(2, deps.size());
    }

    @Test
    void findSecurityBoundariesReturnsCorrectElements() {
        ArchitectureElement sb = createElement(ElementType.SECURITY_BOUNDARY, "Auth");
        ArchitectureElement svc = createElement(ElementType.SERVICE, "Service1");
        List<ArchitectureElementDto> boundaries = queryEngine.findSecurityBoundaries(List.of(sb, svc));
        assertEquals(1, boundaries.size());
        assertEquals("Auth", boundaries.getFirst().name());
    }
}
