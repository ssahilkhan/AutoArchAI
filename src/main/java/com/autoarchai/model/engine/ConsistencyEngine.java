package com.autoarchai.model.engine;

import com.autoarchai.model.dto.ValidationIssue;
import com.autoarchai.model.dto.ValidationResult;
import com.autoarchai.model.entity.ArchitectureElement;
import com.autoarchai.model.entity.ArchitectureRelationship;
import com.autoarchai.model.entity.RelationshipType;
import com.autoarchai.model.entity.ValidationSeverity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component("iameConsistencyValidator")
@Slf4j
public class ConsistencyEngine implements ConsistencyValidator {

    public ValidationResult validate(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<ValidationIssue> issues = new ArrayList<>();
        Map<UUID, ArchitectureElement> elementMap = elements.stream()
                .collect(Collectors.toMap(ArchitectureElement::getId, e -> e));

        issues.addAll(detectOrphanElements(elements, relationships));
        issues.addAll(detectCircularDependencies(elements, relationships, elementMap));
        issues.addAll(detectDuplicateElements(elements));
        issues.addAll(detectInvalidRelationships(relationships, elementMap));
        issues.addAll(detectBrokenReferences(relationships, elementMap));
        issues.addAll(detectMissingServices(elements));

        int errors = (int) issues.stream().filter(i -> i.severity().equals(ValidationSeverity.ERROR.name())).count();
        int warnings = (int) issues.stream().filter(i -> i.severity().equals(ValidationSeverity.WARNING.name())).count();
        int infos = (int) issues.stream().filter(i -> i.severity().equals(ValidationSeverity.INFO.name())).count();

        log.info("Consistency check: {} errors, {} warnings, {} infos", errors, warnings, infos);

        return ValidationResult.builder()
                .valid(errors == 0)
                .errorCount(errors)
                .warningCount(warnings)
                .infoCount(infos)
                .issues(issues)
                .build();
    }

    private List<ValidationIssue> detectOrphanElements(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        List<ValidationIssue> issues = new ArrayList<>();
        Set<UUID> connectedIds = new HashSet<>();
        for (ArchitectureRelationship rel : relationships) {
            connectedIds.add(rel.getSourceElementId());
            connectedIds.add(rel.getTargetElementId());
        }
        for (ArchitectureElement element : elements) {
            if (element.getElementType().name().equals("PROJECT")) continue;
            if (!connectedIds.contains(element.getId())) {
                issues.add(ValidationIssue.builder()
                        .severity(ValidationSeverity.WARNING.name())
                        .code("ORPHAN_ELEMENT")
                        .message("Element '" + element.getName() + "' has no relationships")
                        .elementId(element.getId())
                        .elementName(element.getName())
                        .build());
            }
        }
        return issues;
    }

    private List<ValidationIssue> detectCircularDependencies(List<ArchitectureElement> elements,
                                                              List<ArchitectureRelationship> relationships,
                                                              Map<UUID, ArchitectureElement> elementMap) {
        List<ValidationIssue> issues = new ArrayList<>();
        Map<UUID, Set<UUID>> adjacency = new HashMap<>();
        for (ArchitectureRelationship rel : relationships) {
            if (rel.getRelationshipType() == RelationshipType.DEPENDS_ON || rel.getRelationshipType() == RelationshipType.CALLS) {
                adjacency.computeIfAbsent(rel.getSourceElementId(), k -> new HashSet<>()).add(rel.getTargetElementId());
            }
        }
        Set<UUID> visited = new HashSet<>();
        Set<UUID> recursionStack = new HashSet<>();
        for (UUID nodeId : adjacency.keySet()) {
            detectCycleDfs(nodeId, adjacency, visited, recursionStack, elementMap, issues);
        }
        return issues;
    }

    private void detectCycleDfs(UUID nodeId, Map<UUID, Set<UUID>> adjacency, Set<UUID> visited,
                                 Set<UUID> recursionStack, Map<UUID, ArchitectureElement> elementMap,
                                 List<ValidationIssue> issues) {
        if (recursionStack.contains(nodeId)) {
            ArchitectureElement elem = elementMap.get(nodeId);
            issues.add(ValidationIssue.builder()
                    .severity(ValidationSeverity.ERROR.name())
                    .code("CIRCULAR_DEPENDENCY")
                    .message("Circular dependency detected involving '" + (elem != null ? elem.getName() : nodeId) + "'")
                    .elementId(nodeId)
                    .elementName(elem != null ? elem.getName() : "unknown")
                    .build());
            return;
        }
        if (visited.contains(nodeId)) return;
        visited.add(nodeId);
        recursionStack.add(nodeId);
        for (UUID neighbor : adjacency.getOrDefault(nodeId, Collections.emptySet())) {
            detectCycleDfs(neighbor, adjacency, visited, recursionStack, elementMap, issues);
        }
        recursionStack.remove(nodeId);
    }

    private List<ValidationIssue> detectDuplicateElements(List<ArchitectureElement> elements) {
        List<ValidationIssue> issues = new ArrayList<>();
        Map<String, List<ArchitectureElement>> byNameAndType = elements.stream()
                .collect(Collectors.groupingBy(e -> e.getElementType().name() + ":" + e.getName()));
        for (Map.Entry<String, List<ArchitectureElement>> entry : byNameAndType.entrySet()) {
            if (entry.getValue().size() > 1) {
                for (ArchitectureElement elem : entry.getValue()) {
                    issues.add(ValidationIssue.builder()
                            .severity(ValidationSeverity.WARNING.name())
                            .code("DUPLICATE_ELEMENT")
                            .message("Duplicate element: '" + elem.getName() + "' of type " + elem.getElementType().name())
                            .elementId(elem.getId())
                            .elementName(elem.getName())
                            .build());
                }
            }
        }
        return issues;
    }

    private List<ValidationIssue> detectInvalidRelationships(List<ArchitectureRelationship> relationships,
                                                              Map<UUID, ArchitectureElement> elementMap) {
        List<ValidationIssue> issues = new ArrayList<>();
        for (ArchitectureRelationship rel : relationships) {
            if (!elementMap.containsKey(rel.getSourceElementId())) {
                issues.add(ValidationIssue.builder()
                        .severity(ValidationSeverity.ERROR.name())
                        .code("INVALID_SOURCE")
                        .message("Relationship references non-existent source element: " + rel.getSourceElementId())
                        .relationshipId(rel.getId())
                        .build());
            }
            if (!elementMap.containsKey(rel.getTargetElementId())) {
                issues.add(ValidationIssue.builder()
                        .severity(ValidationSeverity.ERROR.name())
                        .code("INVALID_TARGET")
                        .message("Relationship references non-existent target element: " + rel.getTargetElementId())
                        .relationshipId(rel.getId())
                        .build());
            }
        }
        return issues;
    }

    private List<ValidationIssue> detectBrokenReferences(List<ArchitectureRelationship> relationships,
                                                          Map<UUID, ArchitectureElement> elementMap) {
        List<ValidationIssue> issues = new ArrayList<>();
        Set<UUID> allSourceIds = new HashSet<>();
        Set<UUID> allTargetIds = new HashSet<>();
        for (ArchitectureRelationship rel : relationships) {
            allSourceIds.add(rel.getSourceElementId());
            allTargetIds.add(rel.getTargetElementId());
        }
        for (UUID sourceId : allSourceIds) {
            if (!elementMap.containsKey(sourceId)) {
                issues.add(ValidationIssue.builder()
                        .severity(ValidationSeverity.ERROR.name())
                        .code("BROKEN_REFERENCE")
                        .message("Broken reference to source element: " + sourceId)
                        .build());
            }
        }
        for (UUID targetId : allTargetIds) {
            if (!elementMap.containsKey(targetId)) {
                issues.add(ValidationIssue.builder()
                        .severity(ValidationSeverity.ERROR.name())
                        .code("BROKEN_REFERENCE")
                        .message("Broken reference to target element: " + targetId)
                        .build());
            }
        }
        return issues;
    }

    private List<ValidationIssue> detectMissingServices(List<ArchitectureElement> elements) {
        List<ValidationIssue> issues = new ArrayList<>();
        boolean hasDatabase = elements.stream().anyMatch(e -> e.getElementType().name().equals("DATABASE"));
        boolean hasService = elements.stream().anyMatch(e -> e.getElementType().name().equals("SERVICE"));
        if (hasDatabase && !hasService) {
            issues.add(ValidationIssue.builder()
                    .severity(ValidationSeverity.INFO.name())
                    .code("MISSING_SERVICE")
                    .message("Database exists but no service layer found")
                    .build());
        }
        return issues;
    }
}
