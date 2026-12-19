package com.autoarchai.model.engine;

import com.autoarchai.model.dto.*;
import com.autoarchai.model.entity.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class ModelSerializer {

    private final ObjectMapper objectMapper;
    private final ObjectMapper yamlObjectMapper;

    public SerializedModel serialize(ArchitectureModel model, List<ArchitectureElement> elements,
                                      List<ArchitectureRelationship> relationships) {
        SerializedModelMetadata metadata = SerializedModelMetadata.builder()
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
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();

        List<SerializedElement> serializedElements = elements.stream()
                .map(this::serializeElement)
                .toList();

        List<SerializedRelationship> serializedRelationships = relationships.stream()
                .map(this::serializeRelationship)
                .toList();

        return SerializedModel.builder()
                .formatVersion("1.0.0")
                .metadata(metadata)
                .elements(serializedElements)
                .relationships(serializedRelationships)
                .build();
    }

    public String toJson(SerializedModel model) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(model);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize model to JSON", e);
        }
    }

    public String toYaml(SerializedModel model) {
        try {
            return yamlObjectMapper.writeValueAsString(model);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize model to YAML", e);
        }
    }

    public SerializedModel fromJson(String json) {
        try {
            return objectMapper.readValue(json, SerializedModel.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize model from JSON", e);
        }
    }

    public SerializedModel fromYaml(String yaml) {
        try {
            return yamlObjectMapper.readValue(yaml, SerializedModel.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize model from YAML", e);
        }
    }

    public SerializedModel deserialize(String content, ModelFormat format) {
        return switch (format) {
            case JSON -> fromJson(content);
            case YAML -> fromYaml(content);
        };
    }

    private SerializedElement serializeElement(ArchitectureElement element) {
        return SerializedElement.builder()
                .id(element.getId().toString())
                .type(element.getElementType().name())
                .name(element.getName())
                .description(element.getDescription())
                .sourceDecisionId(element.getSourceDecisionId())
                .sourceRequirementId(element.getSourceRequirementId())
                .attributes(parseJsonMap(element.getAttributes()))
                .metadata(parseJsonMap(element.getMetadata()))
                .build();
    }

    private SerializedRelationship serializeRelationship(ArchitectureRelationship rel) {
        return SerializedRelationship.builder()
                .id(rel.getId().toString())
                .sourceId(rel.getSourceElementId().toString())
                .targetId(rel.getTargetElementId().toString())
                .type(rel.getRelationshipType().name())
                .description(rel.getDescription())
                .bidirectional(rel.getIsBidirectional())
                .metadata(parseJsonMap(rel.getMetadata()))
                .build();
    }

    private Map<String, String> parseJsonMap(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return objectMapper.readValue(json, new com.fasterxml.jackson.core.type.TypeReference<>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }
}
