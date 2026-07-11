package com.autoarchai.model.engine;

import com.autoarchai.decision.entity.ArchitectureDecision;
import com.autoarchai.model.dto.ArchitectureElementDto;
import com.autoarchai.model.dto.ArchitectureRelationshipDto;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.ElementType;
import com.autoarchai.model.entity.RelationshipType;
import com.autoarchai.model.graph.ArchitectureGraph;
import com.autoarchai.model.graph.GraphEdge;
import com.autoarchai.model.graph.GraphNode;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Component("iameArchitectureBuilder")
@RequiredArgsConstructor
@Slf4j
public class ArchitectureBuilder implements ArchitectureModelBuilder {

    private final ObjectMapper objectMapper;

    public BuildResult build(UUID projectId, List<ArchitectureDecision> decisions) {
        List<ArchitectureElement> elements = new ArrayList<>();
        List<ArchitectureRelationship> relationships = new ArrayList<>();
        AtomicInteger elementCounter = new AtomicInteger(0);
        AtomicInteger relationshipCounter = new AtomicInteger(0);

        ArchitectureElement projectElement = createProjectElement(projectId, decisions);
        elements.add(projectElement);
        elementCounter.incrementAndGet();

        Map<String, UUID> elementRegistry = new HashMap<>();
        elementRegistry.put("PROJECT:" + projectId, projectElement.getId());

        for (ArchitectureDecision decision : decisions) {
            List<ArchitecturalComponent> components = mapDecisionToComponents(decision);
            for (ArchitecturalComponent component : components) {
                String key = component.elementType().name() + ":" + component.name();
                if (!elementRegistry.containsKey(key)) {
                    ArchitectureElement element = ArchitectureElement.builder()
                            .id(UUID.randomUUID())
                            .modelId(null)
                            .elementType(component.elementType())
                            .name(component.name())
                            .description(component.description())
                            .sourceDecisionId(decision.getDecisionId())
                            .sourceRequirementId(decision.getSupportingRequirements())
                            .attributes(serializeAttributes(component.attributes()))
                            .metadata(serializeMetadata(Map.of("confidence", String.valueOf(decision.getConfidence()),
                                    "priority", decision.getPriority().name())))
                            .build();
                    elements.add(element);
                    elementRegistry.put(key, element.getId());
                    elementCounter.incrementAndGet();

                    ArchitectureRelationship containment = ArchitectureRelationship.builder()
                            .id(UUID.randomUUID())
                            .modelId(null)
                            .sourceElementId(projectElement.getId())
                            .targetElementId(element.getId())
                            .relationshipType(RelationshipType.CONTAINS)
                            .description("Project contains " + component.elementType().name().toLowerCase())
                            .isBidirectional(false)
                            .build();
                    relationships.add(containment);
                    relationshipCounter.incrementAndGet();
                }
            }

            for (int i = 0; i < components.size(); i++) {
                for (int j = 0; j < components.size(); j++) {
                    if (i == j) continue;
                    ArchitecturalComponent source = components.get(i);
                    ArchitecturalComponent target = components.get(j);
                    if (source.suggestedRelationships().contains(target.elementType())) {
                        String sourceKey = source.elementType().name() + ":" + source.name();
                        String targetKey = target.elementType().name() + ":" + target.name();
                        UUID sourceId = elementRegistry.get(sourceKey);
                        UUID targetId = elementRegistry.get(targetKey);
                        if (sourceId != null && targetId != null) {
                            boolean exists = relationships.stream()
                                    .anyMatch(r -> r.getSourceElementId().equals(sourceId) && r.getTargetElementId().equals(targetId));
                            if (!exists) {
                                RelationshipType relType = determineRelationshipType(source.elementType(), target.elementType());
                                ArchitectureRelationship rel = ArchitectureRelationship.builder()
                                        .id(UUID.randomUUID())
                                        .modelId(null)
                                        .sourceElementId(sourceId)
                                        .targetElementId(targetId)
                                        .relationshipType(relType)
                                        .description(source.name() + " → " + target.name())
                                        .isBidirectional(false)
                                        .build();
                                relationships.add(rel);
                                relationshipCounter.incrementAndGet();
                            }
                        }
                    }
                }
            }
        }

        ArchitectureGraph graph = buildGraph(elements, relationships);
        return new BuildResult(elements, relationships, graph, elementCounter.get(), relationshipCounter.get());
    }

    private ArchitectureElement createProjectElement(UUID projectId, List<ArchitectureDecision> decisions) {
        String name = "Project-" + projectId.toString().substring(0, 8);
        return ArchitectureElement.builder()
                .id(UUID.randomUUID())
                .modelId(null)
                .elementType(ElementType.PROJECT)
                .name(name)
                .description("Root project element containing " + decisions.size() + " architecture decisions")
                .attributes(serializeAttributes(Map.of("projectId", projectId.toString())))
                .metadata(serializeMetadata(Map.of("decisionCount", String.valueOf(decisions.size()))))
                .build();
    }

    private List<ArchitecturalComponent> mapDecisionToComponents(ArchitectureDecision decision) {
        List<ArchitecturalComponent> components = new ArrayList<>();
        String name = decision.getDecisionName();
        String reason = decision.getReason();

        if (reason.contains("microservices") || name.contains("Microservice") || name.contains("Microservices")) {
            components.add(new ArchitecturalComponent(ElementType.MODULE, "Microservices-" + shortId(decision.getDecisionId()),
                    "Microservices module", Map.of("pattern", "microservices"), Set.of(ElementType.SERVICE, ElementType.API, ElementType.DATABASE)));
        }
        if (reason.contains("event_driven") || reason.contains("event driven") || name.contains("Event")) {
            components.add(new ArchitecturalComponent(ElementType.MESSAGE_QUEUE, "EventBus-" + shortId(decision.getDecisionId()),
                    "Event-driven messaging", Map.of("pattern", "event-driven"), Set.of(ElementType.SERVICE)));
            components.add(new ArchitecturalComponent(ElementType.SERVICE, "EventProcessor-" + shortId(decision.getDecisionId()),
                    "Event processing service", Map.of("pattern", "event-driven"), Set.of(ElementType.DATABASE)));
        }
        if (reason.contains("layered") || name.contains("Layered")) {
            components.add(new ArchitecturalComponent(ElementType.MODULE, "PresentationLayer-" + shortId(decision.getDecisionId()),
                    "Presentation layer", Map.of("layer", "presentation"), Set.of(ElementType.CONTROLLER)));
            components.add(new ArchitecturalComponent(ElementType.MODULE, "BusinessLayer-" + shortId(decision.getDecisionId()),
                    "Business logic layer", Map.of("layer", "business"), Set.of(ElementType.SERVICE)));
            components.add(new ArchitecturalComponent(ElementType.MODULE, "DataLayer-" + shortId(decision.getDecisionId()),
                    "Data access layer", Map.of("layer", "data"), Set.of(ElementType.REPOSITORY)));
        }
        if (reason.contains("database") || reason.contains("Database") || reason.contains("sql") || reason.contains("nosql")) {
            boolean isSql = reason.contains("acid") || reason.contains("relational") || reason.contains("sql");
            components.add(new ArchitecturalComponent(ElementType.DATABASE, "PrimaryDB-" + shortId(decision.getDecisionId()),
                    isSql ? "Relational database" : "Document database",
                    Map.of("type", isSql ? "relational" : "document"), Set.of()));
        }
        if (reason.contains("cache") || name.contains("Cache")) {
            components.add(new ArchitecturalComponent(ElementType.CACHE, "CacheLayer-" + shortId(decision.getDecisionId()),
                    "Distributed cache", Map.of("type", "distributed"), Set.of()));
        }
        if (reason.contains("security") || reason.contains("auth") || reason.contains("oauth") || name.contains("Security") || name.contains("Auth")) {
            components.add(new ArchitecturalComponent(ElementType.SECURITY_BOUNDARY, "SecurityBoundary-" + shortId(decision.getDecisionId()),
                    "Security boundary", Map.of("type", "authentication"), Set.of(ElementType.SERVICE)));
        }
        if (reason.contains("api") || name.contains("API") || name.contains("Load Balancer")) {
            components.add(new ArchitecturalComponent(ElementType.API, "ExternalAPI-" + shortId(decision.getDecisionId()),
                    "External API interface", Map.of("type", "rest"), Set.of(ElementType.SERVICE)));
        }
        if (reason.contains("container") || reason.contains("kubernetes") || name.contains("Container")) {
            components.add(new ArchitecturalComponent(ElementType.SERVICE, "ContainerOrchestrator-" + shortId(decision.getDecisionId()),
                    "Container orchestration", Map.of("type", "kubernetes"), Set.of()));
        }
        if (reason.contains("blue_green") || reason.contains("blue-green") || name.contains("Blue Green")) {
            components.add(new ArchitecturalComponent(ElementType.DEPLOYMENT, "BlueGreenDeployment-" + shortId(decision.getDecisionId()),
                    "Blue-green deployment", Map.of("strategy", "blue-green"), Set.of()));
        }
        if (reason.contains("cqrs") || name.contains("CQRS")) {
            components.add(new ArchitecturalComponent(ElementType.MODULE, "CommandSide-" + shortId(decision.getDecisionId()),
                    "CQRS command side", Map.of("pattern", "cqrs-command"), Set.of(ElementType.SERVICE, ElementType.DATABASE)));
            components.add(new ArchitecturalComponent(ElementType.MODULE, "QuerySide-" + shortId(decision.getDecisionId()),
                    "CQRS query side", Map.of("pattern", "cqrs-query"), Set.of(ElementType.SERVICE, ElementType.DATABASE)));
        }

        if (components.isEmpty()) {
            components.add(new ArchitecturalComponent(ElementType.COMPONENT, name + "-" + shortId(decision.getDecisionId()),
                    decision.getReason(), Map.of("decision", decision.getDecisionId()), Set.of()));
        }

        return components;
    }

    private RelationshipType determineRelationshipType(ElementType source, ElementType target) {
        if (source == ElementType.SERVICE && target == ElementType.DATABASE) return RelationshipType.READS_FROM;
        if (source == ElementType.SERVICE && target == ElementType.CACHE) return RelationshipType.READS_FROM;
        if (source == ElementType.CONTROLLER && target == ElementType.SERVICE) return RelationshipType.CALLS;
        if (source == ElementType.SERVICE && target == ElementType.MESSAGE_QUEUE) return RelationshipType.PUBLISHES;
        if (source == ElementType.SECURITY_BOUNDARY && target == ElementType.SERVICE) return RelationshipType.SECURES;
        if (source == ElementType.API && target == ElementType.SERVICE) return RelationshipType.EXPOSES;
        if (source == ElementType.MODULE && target == ElementType.SERVICE) return RelationshipType.CONTAINS;
        return RelationshipType.DEPENDS_ON;
    }

    private ArchitectureGraph buildGraph(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        ArchitectureGraph graph = ArchitectureGraph.empty();
        for (ArchitectureElement element : elements) {
            graph.addNode(GraphNode.builder()
                    .id(element.getId())
                    .type(element.getElementType().name())
                    .name(element.getName())
                    .description(element.getDescription())
                    .sourceDecisionId(element.getSourceDecisionId())
                    .sourceRequirementId(element.getSourceRequirementId())
                    .attributes(parseJsonMap(element.getAttributes()))
                    .metadata(parseJsonMap(element.getMetadata()))
                    .build());
        }
        for (ArchitectureRelationship rel : relationships) {
            graph.addEdge(GraphEdge.builder()
                    .id(rel.getId() != null ? rel.getId() : UUID.randomUUID())
                    .sourceId(rel.getSourceElementId())
                    .targetId(rel.getTargetElementId())
                    .type(rel.getRelationshipType().name())
                    .description(rel.getDescription())
                    .isBidirectional(rel.getIsBidirectional())
                    .metadata(parseJsonMap(rel.getMetadata()))
                    .build());
        }
        return graph;
    }

    private Map<String, String> parseJsonMap(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }

    private String serializeAttributes(Map<String, String> attributes) {
        if (attributes == null || attributes.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(attributes);
        } catch (Exception e) {
            return null;
        }
    }

    private String serializeMetadata(Map<String, String> metadata) {
        if (metadata == null || metadata.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (Exception e) {
            return null;
        }
    }

    private String shortId(String decisionId) {
        if (decisionId == null) return "unknown";
        int lastDash = decisionId.lastIndexOf('-');
        if (lastDash >= 0 && lastDash < decisionId.length() - 1) {
            return decisionId.substring(lastDash + 1);
        }
        return decisionId.length() > 8 ? decisionId.substring(0, 8) : decisionId;
    }

    public record ArchitecturalComponent(
            ElementType elementType,
            String name,
            String description,
            Map<String, String> attributes,
            Set<ElementType> suggestedRelationships) {}

    public record BuildResult(
            List<ArchitectureElement> elements,
            List<ArchitectureRelationship> relationships,
            ArchitectureGraph graph,
            int elementCount,
            int relationshipCount) {}
}
