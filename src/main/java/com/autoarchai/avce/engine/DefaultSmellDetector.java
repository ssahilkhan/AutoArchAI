package com.autoarchai.avce.engine;

import com.autoarchai.avce.dto.ArchitectureSmellDto;
import com.autoarchai.avce.entity.FindingSeverity;
import com.autoarchai.avce.entity.SmellType;
import com.autoarchai.avce.knowledge.SmellRule;
import com.autoarchai.avce.knowledge.ValidationKnowledgeBase;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.ElementType;
import com.autoarchai.model.entity.RelationshipType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component("avceSmellDetector")
@RequiredArgsConstructor
@Slf4j
public class DefaultSmellDetector implements SmellDetector {

    @Qualifier("avceKnowledgeBase")
    private final ValidationKnowledgeBase knowledgeBase;

    private static final Set<RelationshipType> DEPENDENCY_TYPES = Set.of(
            RelationshipType.DEPENDS_ON, RelationshipType.CALLS
    );

    private static final Set<RelationshipType> DATA_ACCESS_TYPES = Set.of(
            RelationshipType.READS_FROM, RelationshipType.WRITES_TO
    );

    @Override
    public List<ArchitectureSmellDto> detectSmells(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<ArchitectureSmellDto> smells = new ArrayList<>();

        Map<UUID, ArchitectureElement> elementMap = elements.stream()
                .collect(Collectors.toMap(ArchitectureElement::getId, e -> e));

        List<ArchitectureRelationship> depRelationships = relationships.stream()
                .filter(r -> DEPENDENCY_TYPES.contains(r.getRelationshipType()))
                .toList();

        smells.addAll(detectGodComponents(elements, depRelationships));
        smells.addAll(detectCircularDependencies(elements, depRelationships));
        smells.addAll(detectLayerViolations(elements, depRelationships, elementMap));
        smells.addAll(detectOrphanComponents(elements, relationships));
        smells.addAll(detectDuplicateResponsibilities(elements));
        smells.addAll(detectHighCoupling(elements, depRelationships));
        smells.addAll(detectLowCohesion(elements, depRelationships, elementMap));
        smells.addAll(detectExcessiveDependencies(elements, depRelationships));
        smells.addAll(detectMissingInterface(elements, depRelationships, elementMap));
        smells.addAll(detectMissingBoundary(elements, relationships));
        smells.addAll(detectImproperDatabaseAccess(elements, relationships, elementMap));
        smells.addAll(detectSharedMutableState(elements, relationships, elementMap));

        log.debug("Detected {} architecture smells across {} elements and {} relationships",
                smells.size(), elements.size(), relationships.size());
        return smells;
    }

    private List<ArchitectureSmellDto> detectGodComponents(List<ArchitectureElement> elements,
                                                           List<ArchitectureRelationship> relationships) {
        SmellRule rule = getRuleForType(SmellType.GOD_COMPONENT);
        int totalElements = elements.size();
        int threshold = totalElements / 2;

        Map<UUID, Set<UUID>> outgoingDeps = buildOutgoingDependencyMap(relationships);

        return elements.stream()
                .filter(e -> outgoingDeps.getOrDefault(e.getId(), Set.of()).size() > threshold)
                .map(e -> ArchitectureSmellDto.builder()
                        .smellType(SmellType.GOD_COMPONENT)
                        .componentName(e.getName())
                        .description("Component '" + e.getName() + "' depends on " +
                                outgoingDeps.getOrDefault(e.getId(), Set.of()).size() +
                                " of " + totalElements + " elements (>50%)")
                        .severity(rule != null ? rule.getSeverity() : FindingSeverity.ERROR)
                        .evidence("Outgoing dependencies: " + outgoingDeps.getOrDefault(e.getId(), Set.of()).size() +
                                ", total elements: " + totalElements)
                        .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                "Split into smaller components with single responsibilities")
                        .elementId(e.getId())
                        .build())
                .toList();
    }

    private List<ArchitectureSmellDto> detectCircularDependencies(List<ArchitectureElement> elements,
                                                                  List<ArchitectureRelationship> relationships) {
        SmellRule rule = getRuleForType(SmellType.CIRCULAR_DEPENDENCY);

        Map<UUID, Set<UUID>> adjacency = new HashMap<>();
        for (ArchitectureElement e : elements) {
            adjacency.put(e.getId(), new LinkedHashSet<>());
        }
        for (ArchitectureRelationship r : relationships) {
            adjacency.computeIfAbsent(r.getSourceElementId(), k -> new LinkedHashSet<>())
                    .add(r.getTargetElementId());
        }

        Set<Set<UUID>> cycles = new HashSet<>();
        Set<UUID> globalVisited = new HashSet<>();

        for (ArchitectureElement e : elements) {
            if (!globalVisited.contains(e.getId())) {
                dfsCycleDetection(e.getId(), adjacency, new LinkedHashSet<>(), new HashSet<>(), cycles, globalVisited);
            }
        }

        List<ArchitectureSmellDto> smells = new ArrayList<>();
        Map<UUID, ArchitectureElement> elementMap = elements.stream()
                .collect(Collectors.toMap(ArchitectureElement::getId, e -> e));

        for (Set<UUID> cycle : cycles) {
            String cycleNames = cycle.stream()
                    .map(id -> elementMap.containsKey(id) ? elementMap.get(id).getName() : id.toString())
                    .collect(Collectors.joining(" -> "));
            String description = "Circular dependency detected: " + cycleNames;

            for (UUID id : cycle) {
                smells.add(ArchitectureSmellDto.builder()
                        .smellType(SmellType.CIRCULAR_DEPENDENCY)
                        .componentName(elementMap.containsKey(id) ? elementMap.get(id).getName() : id.toString())
                        .description(description)
                        .severity(rule != null ? rule.getSeverity() : FindingSeverity.CRITICAL)
                        .evidence("Cycle involves " + cycle.size() + " elements: " + cycleNames)
                        .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                "Break the cycle using dependency inversion or component extraction")
                        .elementId(id)
                        .build());
            }
        }
        return smells;
    }

    private void dfsCycleDetection(UUID current, Map<UUID, Set<UUID>> adjacency,
                                   Set<UUID> recursionStack, Set<UUID> visited,
                                   Set<Set<UUID>> cycles, Set<UUID> globalVisited) {
        visited.add(current);
        globalVisited.add(current);
        recursionStack.add(current);

        for (UUID neighbor : adjacency.getOrDefault(current, Set.of())) {
            if (recursionStack.contains(neighbor)) {
                List<UUID> cycle = new ArrayList<>();
                cycle.add(neighbor);
                cycle.add(current);
                cycles.add(new LinkedHashSet<>(cycle));
            } else if (!visited.contains(neighbor)) {
                dfsCycleDetection(neighbor, adjacency, recursionStack, visited, cycles, globalVisited);
            }
        }

        recursionStack.remove(current);
    }

    private List<ArchitectureSmellDto> detectLayerViolations(List<ArchitectureElement> elements,
                                                             List<ArchitectureRelationship> relationships,
                                                             Map<UUID, ArchitectureElement> elementMap) {
        SmellRule rule = getRuleForType(SmellType.LAYER_VIOLATION);

        Map<UUID, ElementType> typeMap = elements.stream()
                .collect(Collectors.toMap(ArchitectureElement::getId, ArchitectureElement::getElementType));

        return relationships.stream()
                .filter(r -> DEPENDENCY_TYPES.contains(r.getRelationshipType()))
                .filter(r -> {
                    ElementType sourceType = typeMap.get(r.getSourceElementId());
                    ElementType targetType = typeMap.get(r.getTargetElementId());
                    return isLayerViolation(sourceType, targetType);
                })
                .map(r -> {
                    ArchitectureElement source = elementMap.get(r.getSourceElementId());
                    ArchitectureElement target = elementMap.get(r.getTargetElementId());
                    String sourceName = source != null ? source.getName() : r.getSourceElementId().toString();
                    String targetName = target != null ? target.getName() : r.getTargetElementId().toString();
                    ElementType sourceType = typeMap.get(r.getSourceElementId());
                    ElementType targetType = typeMap.get(r.getTargetElementId());

                    return ArchitectureSmellDto.builder()
                            .smellType(SmellType.LAYER_VIOLATION)
                            .componentName(sourceName)
                            .description(sourceName + " (" + sourceType + ") violates layer by depending on " +
                                    targetName + " (" + targetType + ")")
                            .severity(rule != null ? rule.getSeverity() : FindingSeverity.ERROR)
                            .evidence(sourceType + " -> " + targetType + " via " + r.getRelationshipType())
                            .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                    "Restructure dependencies to respect layer boundaries")
                            .elementId(r.getSourceElementId())
                            .build();
                })
                .toList();
    }

    private List<ArchitectureSmellDto> detectOrphanComponents(List<ArchitectureElement> elements,
                                                             List<ArchitectureRelationship> relationships) {
        SmellRule rule = getRuleForType(SmellType.ORPHAN_COMPONENT);

        Set<UUID> allInvolvedIds = new HashSet<>();
        for (ArchitectureRelationship r : relationships) {
            if (r.getRelationshipType() != RelationshipType.CONTAINS) {
                allInvolvedIds.add(r.getSourceElementId());
                allInvolvedIds.add(r.getTargetElementId());
            }
        }

        return elements.stream()
                .filter(e -> !allInvolvedIds.contains(e.getId()))
                .map(e -> ArchitectureSmellDto.builder()
                        .smellType(SmellType.ORPHAN_COMPONENT)
                        .componentName(e.getName())
                        .description("Component '" + e.getName() + "' has no incoming or outgoing relationships")
                        .severity(rule != null ? rule.getSeverity() : FindingSeverity.WARNING)
                        .evidence("Zero relationships (excluding CONTAINS)")
                        .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                "Connect the component to the architecture or remove if unused")
                        .elementId(e.getId())
                        .build())
                .toList();
    }

    private List<ArchitectureSmellDto> detectDuplicateResponsibilities(List<ArchitectureElement> elements) {
        SmellRule rule = getRuleForType(SmellType.DUPLICATE_RESPONSIBILITY);
        List<ArchitectureSmellDto> smells = new ArrayList<>();
        Set<UUID> alreadyReported = new HashSet<>();

        for (int i = 0; i < elements.size(); i++) {
            ArchitectureElement a = elements.get(i);
            for (int j = i + 1; j < elements.size(); j++) {
                ArchitectureElement b = elements.get(j);
                if (alreadyReported.contains(a.getId()) && alreadyReported.contains(b.getId())) {
                    continue;
                }
                int distance = levenshteinDistance(a.getName().toLowerCase(), b.getName().toLowerCase());
                if (distance < 3 && distance > 0) {
                    ArchitectureSmellDto smellA = ArchitectureSmellDto.builder()
                            .smellType(SmellType.DUPLICATE_RESPONSIBILITY)
                            .componentName(a.getName())
                            .description("Similar name to '" + b.getName() + "' (edit distance: " + distance + ")")
                            .severity(rule != null ? rule.getSeverity() : FindingSeverity.WARNING)
                            .evidence("Levenshtein distance between '" + a.getName() + "' and '" +
                                    b.getName() + "' is " + distance)
                            .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                    "Consolidate or differentiate component responsibilities")
                            .elementId(a.getId())
                            .build();
                    smells.add(smellA);
                    alreadyReported.add(a.getId());

                    ArchitectureSmellDto smellB = ArchitectureSmellDto.builder()
                            .smellType(SmellType.DUPLICATE_RESPONSIBILITY)
                            .componentName(b.getName())
                            .description("Similar name to '" + a.getName() + "' (edit distance: " + distance + ")")
                            .severity(rule != null ? rule.getSeverity() : FindingSeverity.WARNING)
                            .evidence("Levenshtein distance between '" + b.getName() + "' and '" +
                                    a.getName() + "' is " + distance)
                            .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                    "Consolidate or differentiate component responsibilities")
                            .elementId(b.getId())
                            .build();
                    smells.add(smellB);
                    alreadyReported.add(b.getId());
                }
            }
        }
        return smells;
    }

    private List<ArchitectureSmellDto> detectHighCoupling(List<ArchitectureElement> elements,
                                                          List<ArchitectureRelationship> relationships) {
        SmellRule rule = getRuleForType(SmellType.HIGH_COUPLING);
        int threshold = 7;
        Map<UUID, Set<UUID>> outgoingDeps = buildOutgoingDependencyMap(relationships);

        return elements.stream()
                .filter(e -> outgoingDeps.getOrDefault(e.getId(), Set.of()).size() > threshold)
                .map(e -> {
                    Set<UUID> deps = outgoingDeps.getOrDefault(e.getId(), Set.of());
                    return ArchitectureSmellDto.builder()
                            .smellType(SmellType.HIGH_COUPLING)
                            .componentName(e.getName())
                            .description("Component '" + e.getName() + "' has " + deps.size() +
                                    " outgoing dependencies (threshold: " + threshold + ")")
                            .severity(rule != null ? rule.getSeverity() : FindingSeverity.WARNING)
                            .evidence("Dependencies: " + deps.size())
                            .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                    "Reduce dependencies through abstraction or facade pattern")
                            .elementId(e.getId())
                            .build();
                })
                .toList();
    }

    private List<ArchitectureSmellDto> detectLowCohesion(List<ArchitectureElement> elements,
                                                         List<ArchitectureRelationship> relationships,
                                                         Map<UUID, ArchitectureElement> elementMap) {
        SmellRule rule = getRuleForType(SmellType.LOW_COHESION);
        int threshold = 3;

        Map<UUID, Set<UUID>> outgoingDeps = buildOutgoingDependencyMap(relationships);
        Map<UUID, Set<UUID>> incomingDeps = buildIncomingDependencyMap(relationships);

        return elements.stream()
                .map(e -> {
                    Set<UUID> connectedIds = new HashSet<>();
                    connectedIds.addAll(outgoingDeps.getOrDefault(e.getId(), Set.of()));
                    connectedIds.addAll(incomingDeps.getOrDefault(e.getId(), Set.of()));

                    Set<ElementType> connectedTypes = connectedIds.stream()
                            .filter(elementMap::containsKey)
                            .map(id -> elementMap.get(id).getElementType())
                            .collect(Collectors.toSet());

                    return new AbstractMap.SimpleEntry<>(e, connectedTypes);
                })
                .filter(entry -> entry.getValue().size() > threshold)
                .map(entry -> {
                    ArchitectureElement e = entry.getKey();
                    Set<ElementType> types = entry.getValue();
                    return ArchitectureSmellDto.builder()
                            .smellType(SmellType.LOW_COHESION)
                            .componentName(e.getName())
                            .description("Component '" + e.getName() + "' interacts with " + types.size() +
                                    " different element types (threshold: " + threshold + ")")
                            .severity(rule != null ? rule.getSeverity() : FindingSeverity.WARNING)
                            .evidence("Connected element types: " + types)
                            .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                    "Split component based on distinct responsibilities")
                            .elementId(e.getId())
                            .build();
                })
                .toList();
    }

    private List<ArchitectureSmellDto> detectExcessiveDependencies(List<ArchitectureElement> elements,
                                                                   List<ArchitectureRelationship> relationships) {
        SmellRule rule = getRuleForType(SmellType.EXCESSIVE_DEPENDENCIES);

        Map<UUID, Set<UUID>> outgoingDeps = buildOutgoingDependencyMap(relationships);

        if (elements.isEmpty()) {
            return List.of();
        }

        double average = elements.stream()
                .mapToLong(e -> outgoingDeps.getOrDefault(e.getId(), Set.of()).size())
                .average()
                .orElse(0.0);

        double threshold = average * 2;

        return elements.stream()
                .filter(e -> outgoingDeps.getOrDefault(e.getId(), Set.of()).size() > threshold)
                .map(e -> {
                    Set<UUID> deps = outgoingDeps.getOrDefault(e.getId(), Set.of());
                    return ArchitectureSmellDto.builder()
                            .smellType(SmellType.EXCESSIVE_DEPENDENCIES)
                            .componentName(e.getName())
                            .description("Component '" + e.getName() + "' has " + deps.size() +
                                    " dependencies, exceeding 2x average (" + String.format("%.1f", average) + ")")
                            .severity(rule != null ? rule.getSeverity() : FindingSeverity.WARNING)
                            .evidence("Dependencies: " + deps.size() + ", average: " +
                                    String.format("%.1f", average) + ", threshold: " + String.format("%.1f", threshold))
                            .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                    "Apply dependency injection or use facade pattern")
                            .elementId(e.getId())
                            .build();
                })
                .toList();
    }

    private List<ArchitectureSmellDto> detectMissingInterface(List<ArchitectureElement> elements,
                                                              List<ArchitectureRelationship> relationships,
                                                              Map<UUID, ArchitectureElement> elementMap) {
        SmellRule rule = getRuleForType(SmellType.MISSING_INTERFACE);
        int threshold = 3;

        Set<UUID> interfaceIds = elements.stream()
                .filter(e -> e.getElementType() == ElementType.INTERFACE)
                .map(ArchitectureElement::getId)
                .collect(Collectors.toSet());

        Set<UUID> implementsTargets = relationships.stream()
                .filter(r -> r.getRelationshipType() == RelationshipType.IMPLEMENTS)
                .map(ArchitectureRelationship::getTargetElementId)
                .collect(Collectors.toSet());

        Map<UUID, Long> incomingCounts = relationships.stream()
                .filter(r -> DEPENDENCY_TYPES.contains(r.getRelationshipType()))
                .collect(Collectors.groupingBy(
                        ArchitectureRelationship::getTargetElementId,
                        Collectors.counting()));

        return elements.stream()
                .filter(e -> {
                    long incoming = incomingCounts.getOrDefault(e.getId(), 0L);
                    boolean hasInterface = interfaceIds.contains(e.getId()) || implementsTargets.contains(e.getId());
                    return incoming > threshold && !hasInterface;
                })
                .map(e -> {
                    long incoming = incomingCounts.getOrDefault(e.getId(), 0L);
                    return ArchitectureSmellDto.builder()
                            .smellType(SmellType.MISSING_INTERFACE)
                            .componentName(e.getName())
                            .description("Component '" + e.getName() + "' has " + incoming +
                                    " incoming dependencies but no associated interface")
                            .severity(rule != null ? rule.getSeverity() : FindingSeverity.INFO)
                            .evidence("Incoming dependencies: " + incoming + ", no INTERFACE element found")
                            .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                    "Define an interface (port) for the component")
                            .elementId(e.getId())
                            .build();
                })
                .toList();
    }

    private List<ArchitectureSmellDto> detectMissingBoundary(List<ArchitectureElement> elements,
                                                             List<ArchitectureRelationship> relationships) {
        SmellRule rule = getRuleForType(SmellType.MISSING_BOUNDARY);

        Set<UUID> moduleIds = elements.stream()
                .filter(e -> e.getElementType() == ElementType.MODULE)
                .map(ArchitectureElement::getId)
                .collect(Collectors.toSet());

        Set<UUID> containedInModules = relationships.stream()
                .filter(r -> r.getRelationshipType() == RelationshipType.CONTAINS && moduleIds.contains(r.getSourceElementId()))
                .map(ArchitectureRelationship::getSourceElementId)
                .collect(Collectors.toSet());

        Set<UUID> modulesWithBoundary = relationships.stream()
                .filter(r -> r.getRelationshipType() == RelationshipType.CONTAINS
                        && moduleIds.contains(r.getSourceElementId()))
                .filter(r -> {
                    ArchitectureElement target = elements.stream()
                            .filter(e -> e.getId().equals(r.getTargetElementId()))
                            .findFirst()
                            .orElse(null);
                    return target != null && (target.getElementType() == ElementType.BOUNDED_CONTEXT
                            || target.getElementType() == ElementType.SECURITY_BOUNDARY);
                })
                .map(ArchitectureRelationship::getSourceElementId)
                .collect(Collectors.toSet());

        return elements.stream()
                .filter(e -> e.getElementType() == ElementType.MODULE)
                .filter(e -> containedInModules.contains(e.getId()))
                .filter(e -> !modulesWithBoundary.contains(e.getId()))
                .map(e -> ArchitectureSmellDto.builder()
                        .smellType(SmellType.MISSING_BOUNDARY)
                        .componentName(e.getName())
                        .description("Module '" + e.getName() + "' has no BOUNDED_CONTEXT or SECURITY_BOUNDARY")
                        .severity(rule != null ? rule.getSeverity() : FindingSeverity.INFO)
                        .evidence("Module contains elements but no boundary definition")
                        .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                "Add boundary elements to define scope and security perimeter")
                        .elementId(e.getId())
                        .build())
                .toList();
    }

    private List<ArchitectureSmellDto> detectImproperDatabaseAccess(List<ArchitectureElement> elements,
                                                                    List<ArchitectureRelationship> relationships,
                                                                    Map<UUID, ArchitectureElement> elementMap) {
        SmellRule rule = getRuleForType(SmellType.IMPROPER_DATABASE_ACCESS);

        Set<UUID> databaseIds = elements.stream()
                .filter(e -> e.getElementType() == ElementType.DATABASE)
                .map(ArchitectureElement::getId)
                .collect(Collectors.toSet());

        return relationships.stream()
                .filter(r -> DATA_ACCESS_TYPES.contains(r.getRelationshipType()))
                .filter(r -> databaseIds.contains(r.getTargetElementId()))
                .filter(r -> {
                    ArchitectureElement source = elementMap.get(r.getSourceElementId());
                    return source != null && source.getElementType() != ElementType.REPOSITORY;
                })
                .map(r -> {
                    ArchitectureElement source = elementMap.get(r.getSourceElementId());
                    ArchitectureElement target = elementMap.get(r.getTargetElementId());
                    String sourceName = source != null ? source.getName() : r.getSourceElementId().toString();
                    String targetName = target != null ? target.getName() : r.getTargetElementId().toString();

                    return ArchitectureSmellDto.builder()
                            .smellType(SmellType.IMPROPER_DATABASE_ACCESS)
                            .componentName(sourceName)
                            .description("Non-repository '" + sourceName + "' directly accesses database '" + targetName + "'")
                            .severity(rule != null ? rule.getSeverity() : FindingSeverity.ERROR)
                            .evidence(source.getElementType() + " has " + r.getRelationshipType() + " to DATABASE")
                            .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                    "Route all database access through repository components")
                            .elementId(r.getSourceElementId())
                            .build();
                })
                .toList();
    }

    private List<ArchitectureSmellDto> detectSharedMutableState(List<ArchitectureElement> elements,
                                                                List<ArchitectureRelationship> relationships,
                                                                Map<UUID, ArchitectureElement> elementMap) {
        SmellRule rule = getRuleForType(SmellType.SHARED_MUTABLE_STATE);

        Set<UUID> databaseIds = elements.stream()
                .filter(e -> e.getElementType() == ElementType.DATABASE)
                .map(ArchitectureElement::getId)
                .collect(Collectors.toSet());

        Map<UUID, List<UUID>> databaseWriters = relationships.stream()
                .filter(r -> r.getRelationshipType() == RelationshipType.WRITES_TO)
                .filter(r -> databaseIds.contains(r.getTargetElementId()))
                .filter(r -> {
                    ArchitectureElement source = elementMap.get(r.getSourceElementId());
                    return source != null && source.getElementType() != ElementType.REPOSITORY;
                })
                .collect(Collectors.groupingBy(
                        ArchitectureRelationship::getTargetElementId,
                        Collectors.mapping(ArchitectureRelationship::getSourceElementId, Collectors.toList())));

        List<ArchitectureSmellDto> smells = new ArrayList<>();
        for (Map.Entry<UUID, List<UUID>> entry : databaseWriters.entrySet()) {
            if (entry.getValue().size() > 1) {
                UUID databaseId = entry.getKey();
                ArchitectureElement database = elementMap.get(databaseId);
                String dbName = database != null ? database.getName() : databaseId.toString();

                for (UUID writerId : entry.getValue()) {
                    ArchitectureElement writer = elementMap.get(writerId);
                    String writerName = writer != null ? writer.getName() : writerId.toString();
                    List<String> coWriters = entry.getValue().stream()
                            .filter(id -> !id.equals(writerId))
                            .map(id -> elementMap.containsKey(id) ? elementMap.get(id).getName() : id.toString())
                            .toList();

                    smells.add(ArchitectureSmellDto.builder()
                            .smellType(SmellType.SHARED_MUTABLE_STATE)
                            .componentName(writerName)
                            .description("Component '" + writerName + "' shares mutable state in '" + dbName +
                                    "' with " + coWriters.size() + " other non-repository components")
                            .severity(rule != null ? rule.getSeverity() : FindingSeverity.WARNING)
                            .evidence("Co-writers of '" + dbName + "': " + String.join(", ", coWriters))
                            .recommendedFix(rule != null ? rule.getRecommendedFix() :
                                    "Introduce a single repository to manage access to shared state")
                            .elementId(writerId)
                            .build());
                }
            }
        }
        return smells;
    }

    private Map<UUID, Set<UUID>> buildOutgoingDependencyMap(List<ArchitectureRelationship> relationships) {
        Map<UUID, Set<UUID>> map = new HashMap<>();
        for (ArchitectureRelationship r : relationships) {
            map.computeIfAbsent(r.getSourceElementId(), k -> new LinkedHashSet<>())
                    .add(r.getTargetElementId());
        }
        return map;
    }

    private Map<UUID, Set<UUID>> buildIncomingDependencyMap(List<ArchitectureRelationship> relationships) {
        Map<UUID, Set<UUID>> map = new HashMap<>();
        for (ArchitectureRelationship r : relationships) {
            map.computeIfAbsent(r.getTargetElementId(), k -> new LinkedHashSet<>())
                    .add(r.getSourceElementId());
        }
        return map;
    }

    private boolean isLayerViolation(ElementType source, ElementType target) {
        if (source == null || target == null) {
            return false;
        }
        if (source == ElementType.REPOSITORY &&
                (target == ElementType.CONTROLLER || target == ElementType.SERVICE)) {
            return true;
        }
        if (source == ElementType.ENTITY &&
                (target == ElementType.REPOSITORY || target == ElementType.SERVICE)) {
            return true;
        }
        return false;
    }

    private int levenshteinDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= b.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + cost
                );
            }
        }
        return dp[a.length()][b.length()];
    }

    private SmellRule getRuleForType(SmellType type) {
        return knowledgeBase.getSmellRulesByType(type).stream()
                .findFirst()
                .orElse(null);
    }
}
