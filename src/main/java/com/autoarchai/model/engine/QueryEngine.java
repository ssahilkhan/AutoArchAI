package com.autoarchai.model.engine;

import com.autoarchai.model.dto.ArchitectureElementDto;
import com.autoarchai.model.dto.ArchitectureRelationshipDto;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.ElementType;
import com.autoarchai.model.graph.ArchitectureGraph;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component("iameQueryEngine")
@Slf4j
public class QueryEngine {

    public List<ArchitectureElementDto> findByType(List<ArchitectureElement> elements, String type) {
        return elements.stream()
                .filter(e -> e.getElementType().name().equalsIgnoreCase(type))
                .map(this::toDto)
                .toList();
    }

    public List<ArchitectureElementDto> findByName(List<ArchitectureElement> elements, String name) {
        String lowerName = name.toLowerCase();
        return elements.stream()
                .filter(e -> e.getName().toLowerCase().contains(lowerName))
                .map(this::toDto)
                .toList();
    }

    public List<ArchitectureElementDto> findDependencies(ArchitectureGraph graph, UUID elementId, List<ArchitectureElement> elements) {
        Set<UUID> visited = new HashSet<>();
        Queue<UUID> queue = new LinkedList<>();
        queue.add(elementId);
        visited.add(elementId);
        while (!queue.isEmpty()) {
            UUID current = queue.poll();
            for (UUID neighbor : graph.getOutgoing(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        visited.remove(elementId);
        Map<UUID, ArchitectureElement> elementMap = elements.stream()
                .collect(Collectors.toMap(ArchitectureElement::getId, e -> e));
        return visited.stream()
                .map(elementMap::get)
                .filter(Objects::nonNull)
                .map(this::toDto)
                .toList();
    }

    public List<ArchitectureElementDto> findDependents(ArchitectureGraph graph, UUID elementId, List<ArchitectureElement> elements) {
        Set<UUID> visited = new HashSet<>();
        Queue<UUID> queue = new LinkedList<>();
        queue.add(elementId);
        visited.add(elementId);
        while (!queue.isEmpty()) {
            UUID current = queue.poll();
            for (UUID neighbor : graph.getIncoming(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        visited.remove(elementId);
        Map<UUID, ArchitectureElement> elementMap = elements.stream()
                .collect(Collectors.toMap(ArchitectureElement::getId, e -> e));
        return visited.stream()
                .map(elementMap::get)
                .filter(Objects::nonNull)
                .map(this::toDto)
                .toList();
    }

    public List<ArchitectureElementDto> findByDecisionSource(List<ArchitectureElement> elements, String decisionId) {
        return elements.stream()
                .filter(e -> decisionId.equals(e.getSourceDecisionId()))
                .map(this::toDto)
                .toList();
    }

    public Map<String, Integer> countByType(List<ArchitectureElement> elements) {
        return elements.stream()
                .collect(Collectors.groupingBy(e -> e.getElementType().name(), Collectors.summingInt(e -> 1)));
    }

    public List<ArchitectureRelationshipDto> findRelationshipsByType(List<ArchitectureRelationship> relationships, String type) {
        return relationships.stream()
                .filter(r -> r.getRelationshipType().name().equalsIgnoreCase(type))
                .map(this::toDto)
                .toList();
    }

    public List<ArchitectureElementDto> findSecurityBoundaries(List<ArchitectureElement> elements) {
        return findByType(elements, "SECURITY_BOUNDARY");
    }

    public List<ArchitectureElementDto> findEventProducers(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        Set<UUID> producerIds = relationships.stream()
                .filter(r -> r.getRelationshipType().name().equals("PUBLISHES"))
                .map(ArchitectureRelationship::getSourceElementId)
                .collect(Collectors.toSet());
        Map<UUID, ArchitectureElement> elementMap = elements.stream()
                .collect(Collectors.toMap(ArchitectureElement::getId, e -> e));
        return producerIds.stream()
                .map(elementMap::get)
                .filter(Objects::nonNull)
                .map(this::toDto)
                .toList();
    }

    public List<ArchitectureElementDto> findEventConsumers(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        Set<UUID> consumerIds = relationships.stream()
                .filter(r -> r.getRelationshipType().name().equals("SUBSCRIBES"))
                .map(ArchitectureRelationship::getTargetElementId)
                .collect(Collectors.toSet());
        Map<UUID, ArchitectureElement> elementMap = elements.stream()
                .collect(Collectors.toMap(ArchitectureElement::getId, e -> e));
        return consumerIds.stream()
                .map(elementMap::get)
                .filter(Objects::nonNull)
                .map(this::toDto)
                .toList();
    }

    private ArchitectureElementDto toDto(ArchitectureElement e) {
        return ArchitectureElementDto.builder()
                .id(e.getId())
                .elementType(e.getElementType().name())
                .name(e.getName())
                .description(e.getDescription())
                .sourceDecisionId(e.getSourceDecisionId())
                .sourceRequirementId(e.getSourceRequirementId())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private ArchitectureRelationshipDto toDto(ArchitectureRelationship r) {
        return ArchitectureRelationshipDto.builder()
                .id(r.getId())
                .sourceElementId(r.getSourceElementId())
                .targetElementId(r.getTargetElementId())
                .relationshipType(r.getRelationshipType().name())
                .description(r.getDescription())
                .isBidirectional(r.getIsBidirectional())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
