package com.autoarchai.model.service;

import com.autoarchai.decision.entity.ArchitectureDecision;
import com.autoarchai.decision.repository.ArchitectureDecisionRepository;
import com.autoarchai.model.dto.*;
import com.autoarchai.model.engine.ArchitectureBuilder;
import com.autoarchai.model.engine.ConsistencyEngine;
import com.autoarchai.model.engine.ModelSerializer;
import com.autoarchai.model.engine.QueryEngine;
import com.autoarchai.model.entity.*;
import com.autoarchai.model.graph.ArchitectureGraph;
import com.autoarchai.model.graph.GraphEdge;
import com.autoarchai.model.graph.GraphNode;
import com.autoarchai.model.repository.ArchitectureElementRepository;
import com.autoarchai.model.repository.ArchitectureModelRepository;
import com.autoarchai.model.repository.ArchitectureRelationshipRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArchitectureService {

    private final ArchitectureModelRepository modelRepository;
    private final ArchitectureElementRepository elementRepository;
    private final ArchitectureRelationshipRepository relationshipRepository;
    private final ArchitectureDecisionRepository decisionRepository;
    private final ArchitectureBuilder architectureBuilder;
    private final ConsistencyEngine consistencyEngine;
    private final ModelSerializer modelSerializer;
    private final QueryEngine queryEngine;

    @Transactional
    public ArchitectureModelDto buildModel(UUID projectId) {
        List<ArchitectureDecision> decisions = decisionRepository.findByProjectIdAndSupersededByIsNullOrderByCreatedAtDesc(projectId);
        if (decisions.isEmpty()) {
            throw new IllegalStateException("No architecture decisions found for project " + projectId);
        }

        ArchitectureBuilder.BuildResult buildResult = architectureBuilder.build(projectId, decisions);

        Integer previousVersion = modelRepository.findByProjectIdOrderByVersionDesc(projectId).stream()
                .findFirst()
                .map(ArchitectureModel::getVersion)
                .orElse(0);

        ArchitectureModel model = ArchitectureModel.builder()
                .projectId(projectId)
                .modelName("Architecture Model v" + (previousVersion + 1))
                .description("Auto-generated from " + decisions.size() + " architecture decisions")
                .version(previousVersion + 1)
                .decisionVersion(decisions.getFirst().getVersion())
                .generationReason("Generated from decisions for project " + projectId)
                .elementCount(buildResult.elementCount())
                .relationshipCount(buildResult.relationshipCount())
                .isValid(true)
                .validationErrorCount(0)
                .build();

        ArchitectureModel savedModel = modelRepository.save(model);

        for (ArchitectureElement element : buildResult.elements()) {
            element.setModelId(savedModel.getId());
        }
        for (ArchitectureRelationship rel : buildResult.relationships()) {
            rel.setModelId(savedModel.getId());
        }

        Map<UUID, UUID> elementIdMap = new LinkedHashMap<>();
        List<ArchitectureElement> elementsToSave = buildResult.elements();
        for (ArchitectureElement element : elementsToSave) {
            UUID tempId = element.getId();
            element.setId(null);
            elementIdMap.put(tempId, null);
        }
        List<ArchitectureElement> savedElements = elementRepository.saveAll(elementsToSave);
        for (int i = 0; i < elementsToSave.size(); i++) {
            UUID tempId = new ArrayList<>(elementIdMap.keySet()).get(i);
            elementIdMap.put(tempId, savedElements.get(i).getId());
            elementsToSave.get(i).setId(savedElements.get(i).getId());
        }

        for (ArchitectureRelationship rel : buildResult.relationships()) {
            UUID newSource = elementIdMap.get(rel.getSourceElementId());
            UUID newTarget = elementIdMap.get(rel.getTargetElementId());
            if (newSource != null) rel.setSourceElementId(newSource);
            if (newTarget != null) rel.setTargetElementId(newTarget);
            rel.setId(null);
        }
        relationshipRepository.saveAll(buildResult.relationships());

        ValidationResult validation = consistencyEngine.validate(savedElements, buildResult.relationships());
        savedModel.setIsValid(validation.valid());
        savedModel.setValidationErrorCount(validation.errorCount());

        try {
            SerializedModel serialized = modelSerializer.serialize(savedModel, savedElements, buildResult.relationships());
            savedModel.setSnapshot(modelSerializer.toJson(serialized));
        } catch (Exception e) {
            log.warn("Failed to serialize model snapshot", e);
        }

        modelRepository.save(savedModel);
        log.info("Built architecture model {} for project {} with {} elements and {} relationships",
                savedModel.getId(), projectId, buildResult.elementCount(), buildResult.relationshipCount());

        return toDto(savedModel, savedElements, buildResult.relationships());
    }

    @Cacheable(value = "architectureModels", key = "#projectId")
    public ArchitectureModelDto getModel(UUID projectId) {
        ArchitectureModel model = modelRepository.findTopByProjectIdOrderByVersionDesc(projectId)
                .orElseThrow(() -> new IllegalStateException("No architecture model found for project " + projectId));
        List<ArchitectureElement> elements = elementRepository.findByModelId(model.getId());
        List<ArchitectureRelationship> relationships = relationshipRepository.findByModelId(model.getId());
        return toDto(model, elements, relationships);
    }

    public ArchitectureModelDto getModelById(UUID modelId) {
        ArchitectureModel model = modelRepository.findById(modelId)
                .orElseThrow(() -> new IllegalStateException("Architecture model not found: " + modelId));
        List<ArchitectureElement> elements = elementRepository.findByModelId(model.getId());
        List<ArchitectureRelationship> relationships = relationshipRepository.findByModelId(model.getId());
        return toDto(model, elements, relationships);
    }

    public ArchitectureGraphDto getGraph(UUID modelId) {
        ArchitectureModel model = modelRepository.findById(modelId)
                .orElseThrow(() -> new IllegalStateException("Architecture model not found: " + modelId));
        List<ArchitectureElement> elements = elementRepository.findByModelId(modelId);
        List<ArchitectureRelationship> relationships = relationshipRepository.findByModelId(modelId);

        ArchitectureGraph graph = buildInMemoryGraph(elements, relationships);
        Map<String, Integer> nodesByType = elements.stream()
                .collect(Collectors.groupingBy(e -> e.getElementType().name(), Collectors.summingInt(e -> 1)));
        Map<String, Integer> edgesByType = relationships.stream()
                .collect(Collectors.groupingBy(r -> r.getRelationshipType().name(), Collectors.summingInt(r -> 1)));

        List<GraphNodeDto> nodeDtos = graph.getNodes().values().stream()
                .map(n -> GraphNodeDto.builder()
                        .id(n.getId())
                        .type(n.getType())
                        .name(n.getName())
                        .description(n.getDescription())
                        .inDegree(graph.getInDegree(n.getId()))
                        .outDegree(graph.getOutDegree(n.getId()))
                        .attributes(n.getAttributes())
                        .build())
                .toList();

        List<GraphEdgeDto> edgeDtos = graph.getEdges().values().stream()
                .map(e -> GraphEdgeDto.builder()
                        .id(e.getId())
                        .sourceId(e.getSourceId())
                        .targetId(e.getTargetId())
                        .type(e.getType())
                        .bidirectional(e.getIsBidirectional())
                        .description(e.getDescription())
                        .metadata(e.getMetadata())
                        .build())
                .toList();

        return ArchitectureGraphDto.builder()
                .modelId(modelId)
                .nodes(nodeDtos)
                .edges(edgeDtos)
                .nodeCount(nodeDtos.size())
                .edgeCount(edgeDtos.size())
                .nodesByType(nodesByType)
                .edgesByType(edgesByType)
                .build();
    }

    public List<ArchitectureElementDto> getNodes(UUID modelId) {
        List<ArchitectureElement> elements = elementRepository.findByModelId(modelId);
        return elements.stream().map(this::toElementDto).toList();
    }

    public List<ArchitectureRelationshipDto> getEdges(UUID modelId) {
        List<ArchitectureRelationship> relationships = relationshipRepository.findByModelId(modelId);
        return relationships.stream().map(this::toRelationshipDto).toList();
    }

    public ValidationResult validate(UUID modelId) {
        List<ArchitectureElement> elements = elementRepository.findByModelId(modelId);
        List<ArchitectureRelationship> relationships = relationshipRepository.findByModelId(modelId);
        return consistencyEngine.validate(elements, relationships);
    }

    public List<ArchitectureModelDto> getHistory(UUID projectId) {
        List<ArchitectureModel> models = modelRepository.findByProjectIdOrderByVersionDesc(projectId);
        return models.stream().map(m -> {
            List<ArchitectureElement> elements = elementRepository.findByModelId(m.getId());
            List<ArchitectureRelationship> relationships = relationshipRepository.findByModelId(m.getId());
            return toDto(m, elements, relationships);
        }).toList();
    }

    @Transactional
    public SerializedModel importModel(UUID projectId, String content, ModelFormat format) {
        SerializedModel imported = modelSerializer.deserialize(content, format);
        Integer previousVersion = modelRepository.findByProjectIdOrderByVersionDesc(projectId).stream()
                .findFirst()
                .map(ArchitectureModel::getVersion)
                .orElse(0);

        ArchitectureModel model = ArchitectureModel.builder()
                .projectId(projectId)
                .modelName(imported.metadata().modelName())
                .description(imported.metadata().description())
                .version(previousVersion + 1)
                .decisionVersion(imported.metadata().decisionVersion())
                .generationReason("Imported from " + format.name() + " file")
                .elementCount(imported.elements().size())
                .relationshipCount(imported.relationships().size())
                .isValid(true)
                .build();

        ArchitectureModel savedModel = modelRepository.save(model);

        List<ArchitectureElement> elements = new ArrayList<>();
        Map<String, UUID> idMapping = new HashMap<>();
        for (SerializedElement se : imported.elements()) {
            UUID newId = UUID.randomUUID();
            idMapping.put(se.id(), newId);
            ArchitectureElement element = ArchitectureElement.builder()
                    .id(newId)
                    .modelId(savedModel.getId())
                    .elementType(ElementType.valueOf(se.type()))
                    .name(se.name())
                    .description(se.description())
                    .sourceDecisionId(se.sourceDecisionId())
                    .sourceRequirementId(se.sourceRequirementId())
                    .build();
            elements.add(element);
        }
        elementRepository.saveAll(elements);

        List<ArchitectureRelationship> relationships = new ArrayList<>();
        for (SerializedRelationship sr : imported.relationships()) {
            UUID sourceId = idMapping.get(sr.sourceId());
            UUID targetId = idMapping.get(sr.targetId());
            if (sourceId != null && targetId != null) {
                ArchitectureRelationship rel = ArchitectureRelationship.builder()
                        .modelId(savedModel.getId())
                        .sourceElementId(sourceId)
                        .targetElementId(targetId)
                        .relationshipType(RelationshipType.valueOf(sr.type()))
                        .description(sr.description())
                        .isBidirectional(sr.bidirectional() != null ? sr.bidirectional() : false)
                        .build();
                relationships.add(rel);
            }
        }
        relationshipRepository.saveAll(relationships);

        ValidationResult validation = consistencyEngine.validate(elements, relationships);
        savedModel.setIsValid(validation.valid());
        savedModel.setValidationErrorCount(validation.errorCount());
        modelRepository.save(savedModel);

        return modelSerializer.serialize(savedModel, elements, relationships);
    }

    public String exportModel(UUID modelId, ModelFormat format) {
        ArchitectureModel model = modelRepository.findById(modelId)
                .orElseThrow(() -> new IllegalStateException("Architecture model not found: " + modelId));
        List<ArchitectureElement> elements = elementRepository.findByModelId(modelId);
        List<ArchitectureRelationship> relationships = relationshipRepository.findByModelId(modelId);

        SerializedModel serialized = modelSerializer.serialize(model, elements, relationships);
        return switch (format) {
            case JSON -> modelSerializer.toJson(serialized);
            case YAML -> modelSerializer.toYaml(serialized);
        };
    }

    private ArchitectureGraph buildInMemoryGraph(List<ArchitectureElement> elements, List<ArchitectureRelationship> relationships) {
        ArchitectureGraph graph = ArchitectureGraph.empty();
        for (ArchitectureElement element : elements) {
            graph.addNode(GraphNode.builder()
                    .id(element.getId())
                    .type(element.getElementType().name())
                    .name(element.getName())
                    .description(element.getDescription())
                    .sourceDecisionId(element.getSourceDecisionId())
                    .sourceRequirementId(element.getSourceRequirementId())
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
                    .build());
        }
        return graph;
    }

    private ArchitectureModelDto toDto(ArchitectureModel model, List<ArchitectureElement> elements,
                                        List<ArchitectureRelationship> relationships) {
        return ArchitectureModelDto.builder()
                .id(model.getId())
                .projectId(model.getProjectId())
                .modelName(model.getModelName())
                .description(model.getDescription())
                .version(model.getVersion())
                .decisionVersion(model.getDecisionVersion())
                .generationReason(model.getGenerationReason())
                .elementCount(model.getElementCount())
                .relationshipCount(model.getRelationshipCount())
                .isValid(model.getIsValid())
                .validationErrorCount(model.getValidationErrorCount())
                .elements(elements.stream().map(this::toElementDto).toList())
                .relationships(relationships.stream().map(this::toRelationshipDto).toList())
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();
    }

    private ArchitectureElementDto toElementDto(ArchitectureElement e) {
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

    private ArchitectureRelationshipDto toRelationshipDto(ArchitectureRelationship r) {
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
