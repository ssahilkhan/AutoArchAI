package com.autoarchai.model.graph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ArchitectureGraphTest {

    private ArchitectureGraph graph;

    @BeforeEach
    void setUp() {
        graph = ArchitectureGraph.empty();
    }

    @Test
    void emptyGraphHasNoNodesOrEdges() {
        assertTrue(graph.getNodes().isEmpty());
        assertTrue(graph.getEdges().isEmpty());
    }

    @Test
    void addNodeIncreasesNodeCount() {
        UUID id = UUID.randomUUID();
        graph.addNode(GraphNode.builder().id(id).type("SERVICE").name("A").build());
        assertEquals(1, graph.getNodes().size());
    }

    @Test
    void addEdgeIncreasesEdgeCount() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        graph.addNode(GraphNode.builder().id(a).type("SERVICE").name("A").build());
        graph.addNode(GraphNode.builder().id(b).type("DATABASE").name("B").build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(a).targetId(b).type("READS_FROM").isBidirectional(false).build());
        assertEquals(1, graph.getEdges().size());
    }

    @Test
    void directedEdgeUpdatesAdjacencyLists() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        graph.addNode(GraphNode.builder().id(a).type("SERVICE").name("A").build());
        graph.addNode(GraphNode.builder().id(b).type("DATABASE").name("B").build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(a).targetId(b).type("READS_FROM").isBidirectional(false).build());
        assertEquals(1, graph.getOutgoing(a).size());
        assertEquals(0, graph.getIncoming(a).size());
        assertEquals(0, graph.getOutgoing(b).size());
        assertEquals(1, graph.getIncoming(b).size());
    }

    @Test
    void bidirectionalEdgeUpdatesBothDirections() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        graph.addNode(GraphNode.builder().id(a).type("SERVICE").name("A").build());
        graph.addNode(GraphNode.builder().id(b).type("SERVICE").name("B").build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(a).targetId(b).type("DEPENDS_ON").isBidirectional(true).build());
        assertEquals(1, graph.getOutgoing(a).size());
        assertEquals(1, graph.getIncoming(a).size());
        assertEquals(1, graph.getOutgoing(b).size());
        assertEquals(1, graph.getIncoming(b).size());
    }

    @Test
    void findPathReturnsCorrectPath() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();
        graph.addNode(GraphNode.builder().id(a).type("SERVICE").name("A").build());
        graph.addNode(GraphNode.builder().id(b).type("SERVICE").name("B").build());
        graph.addNode(GraphNode.builder().id(c).type("DATABASE").name("C").build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(a).targetId(b).type("CALLS").isBidirectional(false).build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(b).targetId(c).type("READS_FROM").isBidirectional(false).build());
        List<UUID> path = graph.findPath(a, c);
        assertEquals(3, path.size());
        assertEquals(a, path.get(0));
        assertEquals(b, path.get(1));
        assertEquals(c, path.get(2));
    }

    @Test
    void findPathReturnsEmptyWhenNoPath() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        graph.addNode(GraphNode.builder().id(a).type("SERVICE").name("A").build());
        graph.addNode(GraphNode.builder().id(b).type("DATABASE").name("B").build());
        List<UUID> path = graph.findPath(a, b);
        assertTrue(path.isEmpty());
    }

    @Test
    void noCyclesInAcyclicGraph() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();
        graph.addNode(GraphNode.builder().id(a).type("SERVICE").name("A").build());
        graph.addNode(GraphNode.builder().id(b).type("SERVICE").name("B").build());
        graph.addNode(GraphNode.builder().id(c).type("DATABASE").name("C").build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(a).targetId(b).type("CALLS").isBidirectional(false).build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(b).targetId(c).type("READS_FROM").isBidirectional(false).build());
        assertFalse(graph.hasCycles());
    }

    @Test
    void detectsCyclesInCyclicGraph() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        graph.addNode(GraphNode.builder().id(a).type("SERVICE").name("A").build());
        graph.addNode(GraphNode.builder().id(b).type("SERVICE").name("B").build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(a).targetId(b).type("DEPENDS_ON").isBidirectional(false).build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(b).targetId(a).type("DEPENDS_ON").isBidirectional(false).build());
        assertTrue(graph.hasCycles());
    }

    @Test
    void getInDegreeAndOutDegreeReturnCorrectValues() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID c = UUID.randomUUID();
        graph.addNode(GraphNode.builder().id(a).type("SERVICE").name("A").build());
        graph.addNode(GraphNode.builder().id(b).type("SERVICE").name("B").build());
        graph.addNode(GraphNode.builder().id(c).type("DATABASE").name("C").build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(a).targetId(b).type("CALLS").isBidirectional(false).build());
        graph.addEdge(GraphEdge.builder().id(UUID.randomUUID()).sourceId(b).targetId(c).type("READS_FROM").isBidirectional(false).build());
        assertEquals(0, graph.getInDegree(a));
        assertEquals(1, graph.getOutDegree(a));
        assertEquals(1, graph.getInDegree(b));
        assertEquals(1, graph.getOutDegree(b));
        assertEquals(1, graph.getInDegree(c));
        assertEquals(0, graph.getOutDegree(c));
    }
}
