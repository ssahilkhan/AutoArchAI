package com.autoarchai.model.graph;

import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import lombok.Builder;
import lombok.Getter;

import java.util.*;

@Getter
@Builder
public class ArchitectureGraph {

    private final Map<UUID, GraphNode> nodes;
    private final Map<UUID, GraphEdge> edges;
    private final Map<UUID, Set<UUID>> adjacencyList;
    private final Map<UUID, Set<UUID>> reverseAdjacencyList;

    public static ArchitectureGraph empty() {
        return ArchitectureGraph.builder()
                .nodes(new LinkedHashMap<>())
                .edges(new LinkedHashMap<>())
                .adjacencyList(new HashMap<>())
                .reverseAdjacencyList(new HashMap<>())
                .build();
    }

    public void addNode(GraphNode node) {
        nodes.put(node.getId(), node);
        adjacencyList.putIfAbsent(node.getId(), new LinkedHashSet<>());
        reverseAdjacencyList.putIfAbsent(node.getId(), new LinkedHashSet<>());
    }

    public void addEdge(GraphEdge edge) {
        edges.put(edge.getId(), edge);
        adjacencyList.computeIfAbsent(edge.getSourceId(), k -> new LinkedHashSet<>()).add(edge.getTargetId());
        reverseAdjacencyList.computeIfAbsent(edge.getTargetId(), k -> new LinkedHashSet<>()).add(edge.getSourceId());
        if (edge.getIsBidirectional()) {
            adjacencyList.computeIfAbsent(edge.getTargetId(), k -> new LinkedHashSet<>()).add(edge.getSourceId());
            reverseAdjacencyList.computeIfAbsent(edge.getSourceId(), k -> new LinkedHashSet<>()).add(edge.getTargetId());
        }
    }

    public Set<UUID> getOutgoing(UUID nodeId) {
        return adjacencyList.getOrDefault(nodeId, Collections.emptySet());
    }

    public Set<UUID> getIncoming(UUID nodeId) {
        return reverseAdjacencyList.getOrDefault(nodeId, Collections.emptySet());
    }

    public int getInDegree(UUID nodeId) {
        return reverseAdjacencyList.getOrDefault(nodeId, Collections.emptySet()).size();
    }

    public int getOutDegree(UUID nodeId) {
        return adjacencyList.getOrDefault(nodeId, Collections.emptySet()).size();
    }

    public List<UUID> findPath(UUID sourceId, UUID targetId) {
        if (sourceId.equals(targetId)) return List.of(sourceId);
        Map<UUID, UUID> parentMap = new HashMap<>();
        Queue<UUID> queue = new LinkedList<>();
        queue.add(sourceId);
        parentMap.put(sourceId, null);
        while (!queue.isEmpty()) {
            UUID current = queue.poll();
            for (UUID neighbor : getOutgoing(current)) {
                if (!parentMap.containsKey(neighbor)) {
                    parentMap.put(neighbor, current);
                    if (neighbor.equals(targetId)) {
                        return reconstructPath(parentMap, targetId);
                    }
                    queue.add(neighbor);
                }
            }
        }
        return List.of();
    }

    public boolean hasCycles() {
        Set<UUID> visited = new HashSet<>();
        Set<UUID> recursionStack = new HashSet<>();
        for (UUID nodeId : nodes.keySet()) {
            if (dfsDetectCycle(nodeId, visited, recursionStack)) {
                return true;
            }
        }
        return false;
    }

    public List<List<UUID>> getStronglyConnectedComponents() {
        Set<UUID> visited = new HashSet<>();
        Deque<UUID> stack = new ArrayDeque<>();
        for (UUID nodeId : nodes.keySet()) {
            if (!visited.contains(nodeId)) {
                fillOrder(nodeId, visited, stack);
            }
        }
        Map<UUID, Set<UUID>> transposed = transpose();
        visited.clear();
        List<List<UUID>> components = new ArrayList<>();
        while (!stack.isEmpty()) {
            UUID v = stack.pop();
            if (!visited.contains(v)) {
                List<UUID> component = new ArrayList<>();
                dfsTranspose(v, visited, transposed, component);
                components.add(component);
            }
        }
        return components;
    }

    private List<UUID> reconstructPath(Map<UUID, UUID> parentMap, UUID target) {
        List<UUID> path = new ArrayList<>();
        UUID current = target;
        while (current != null) {
            path.addFirst(current);
            current = parentMap.get(current);
        }
        return path;
    }

    private boolean dfsDetectCycle(UUID nodeId, Set<UUID> visited, Set<UUID> recursionStack) {
        if (recursionStack.contains(nodeId)) return true;
        if (visited.contains(nodeId)) return false;
        visited.add(nodeId);
        recursionStack.add(nodeId);
        for (UUID neighbor : getOutgoing(nodeId)) {
            if (dfsDetectCycle(neighbor, visited, recursionStack)) return true;
        }
        recursionStack.remove(nodeId);
        return false;
    }

    private void fillOrder(UUID nodeId, Set<UUID> visited, Deque<UUID> stack) {
        visited.add(nodeId);
        for (UUID neighbor : getOutgoing(nodeId)) {
            if (!visited.contains(neighbor)) {
                fillOrder(neighbor, visited, stack);
            }
        }
        stack.push(nodeId);
    }

    private Map<UUID, Set<UUID>> transpose() {
        Map<UUID, Set<UUID>> transposed = new HashMap<>();
        for (UUID nodeId : nodes.keySet()) {
            transposed.put(nodeId, new HashSet<>());
        }
        for (GraphEdge edge : edges.values()) {
            transposed.computeIfAbsent(edge.getTargetId(), k -> new HashSet<>()).add(edge.getSourceId());
        }
        return transposed;
    }

    private void dfsTranspose(UUID nodeId, Set<UUID> visited, Map<UUID, Set<UUID>> graph, List<UUID> component) {
        visited.add(nodeId);
        component.add(nodeId);
        for (UUID neighbor : graph.getOrDefault(nodeId, Collections.emptySet())) {
            if (!visited.contains(neighbor)) {
                dfsTranspose(neighbor, visited, graph, component);
            }
        }
    }
}
