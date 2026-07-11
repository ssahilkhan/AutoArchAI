package com.autoarchai.reasoning.engine;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementRelationshipDto;
import com.autoarchai.reasoning.context.ContextBuilder;
import com.autoarchai.reasoning.entity.ObservationType;
import com.autoarchai.reasoning.entity.ReasoningObservation;
import com.autoarchai.reasoning.entity.ReasoningSession;
import com.autoarchai.reasoning.entity.ValidationStatus;
import com.autoarchai.reasoning.prompt.PromptEngine;
import com.autoarchai.reasoning.provider.AIProvider;
import com.autoarchai.reasoning.provider.AIProviderFactory;
import com.autoarchai.reasoning.validation.EngineeringValidator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component("hrreReasoningEngine")
@RequiredArgsConstructor
@Slf4j
public class RequirementReasoningEngine implements ReasoningEngine {

    private final PromptEngine promptEngine;
    private final ContextBuilder contextBuilder;
    private final AIProviderFactory providerFactory;
    private final EngineeringValidator engineeringValidator;
    private final ObjectMapper objectMapper;

    public ReasoningResult reason(
            UUID documentId, UUID projectId, ParseResultDto parseResult,
            String providerName, String promptTemplateId) {

        long startTime = System.currentTimeMillis();
        AIProvider provider = providerName != null && !providerName.isEmpty()
                ? providerFactory.getProvider(providerName)
                : providerFactory.getDefaultProvider();

        String templateId = promptTemplateId != null ? promptTemplateId : "requirement-analysis";
        Map<String, String> context = contextBuilder.buildAnalysisContext(parseResult);
        int tokenUsage = contextBuilder.estimateTokenUsage(context);

        String systemPrompt = promptEngine.getSystemPrompt(templateId);
        String userPrompt = promptEngine.render(templateId, context);

        log.info("Running reasoning with provider '{}', template '{}', ~{} tokens",
                provider.getProviderName(), templateId, tokenUsage);

        String aiResponse = provider.analyze(systemPrompt, userPrompt);

        List<ReasoningObservation> observations = parseObservations(aiResponse, parseResult);

        boolean validated = engineeringValidator.validate(observations, parseResult);

        long processingTime = System.currentTimeMillis() - startTime;

        ReasoningSession session = ReasoningSession.builder()
                .documentId(documentId)
                .projectId(projectId)
                .promptVersion(promptEngine.getCurrentVersion())
                .aiProvider(provider.getProviderName())
                .processingTimeMs(processingTime)
                .tokenUsage(tokenUsage)
                .requirementsInputCount(parseResult.requirementCount())
                .validationStatus(validated ? ValidationStatus.PASSED : ValidationStatus.PARTIAL)
                .createdAt(LocalDateTime.now())
                .build();

        log.info("Reasoning completed: {} observations in {}ms (validated: {})",
                observations.size(), processingTime, validated);

        return ReasoningResult.builder()
                .session(session)
                .observations(observations)
                .processingTimeMs(processingTime)
                .aiProvider(provider.getProviderName())
                .promptVersion(promptEngine.getCurrentVersion())
                .tokenUsage(tokenUsage)
                .validated(validated)
                .build();
    }

    public List<ReasoningObservation> analyzeRequirementSet(
            List<RequirementDto> requirements,
            List<RequirementRelationshipDto> relationships,
            UUID documentId, UUID projectId, String providerName) {

        long startTime = System.currentTimeMillis();
        AIProvider provider = providerName != null && !providerName.isEmpty()
                ? providerFactory.getProvider(providerName)
                : providerFactory.getDefaultProvider();

        Map<String, String> analysisContext = contextBuilder.buildCrossReferenceContext(requirements, relationships);
        String systemPrompt = promptEngine.getSystemPrompt("cross-reference-validation");
        String userPrompt = promptEngine.render("cross-reference-validation", analysisContext);

        String aiResponse = provider.analyze(systemPrompt, userPrompt);

        ParseResultDto dummyResult = ParseResultDto.builder()
                .requirements(requirements)
                .relationships(relationships)
                .build();

        List<ReasoningObservation> observations = parseObservations(aiResponse, dummyResult);

        log.info("Cross-reference analysis: {} observations in {}ms",
                observations.size(), System.currentTimeMillis() - startTime);

        return observations;
    }

    private List<ReasoningObservation> parseObservations(String aiResponse, ParseResultDto parseResult) {
        List<ReasoningObservation> observations = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(aiResponse);
            JsonNode obsArray = root.get("observations");
            if (obsArray != null && obsArray.isArray()) {
                for (JsonNode node : obsArray) {
                    try {
                        var obs = parseObservation(node);
                        if (obs != null) {
                            observations.add(obs);
                        }
                    } catch (Exception e) {
                        log.warn("Failed to parse individual observation: {}", e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Failed to parse AI response as JSON: {}", e.getMessage());
            log.debug("Raw AI response: {}", aiResponse);
        }

        return observations;
    }

    private ReasoningObservation parseObservation(JsonNode node) {
        String typeStr = node.has("type") ? node.get("type").asText() : null;
        if (typeStr == null || typeStr.isEmpty()) {
            return null;
        }

        ObservationType type;
        try {
            type = ObservationType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            log.warn("Unknown observation type: {}", typeStr);
            return null;
        }

        UUID reqId = null;
        if (node.has("supportingRequirementIds") && node.get("supportingRequirementIds").isArray()
                && node.get("supportingRequirementIds").size() > 0) {
            var first = node.get("supportingRequirementIds").get(0);
            if (first != null && !first.isNull()) {
                try {
                    reqId = UUID.fromString(first.asText());
                } catch (IllegalArgumentException ignored) {}
            }
        }

        List<UUID> supportingIds = new ArrayList<>();
        if (node.has("supportingRequirementIds") && node.get("supportingRequirementIds").isArray()) {
            for (JsonNode idNode : node.get("supportingRequirementIds")) {
                try {
                    supportingIds.add(UUID.fromString(idNode.asText()));
                } catch (IllegalArgumentException ignored) {}
            }
        }

        return ReasoningObservation.builder()
                .requirementId(reqId)
                .observationType(type)
                .title(getNodeText(node, "title"))
                .description(getNodeText(node, "description"))
                .reason(getNodeText(node, "reason"))
                .evidence(getNodeText(node, "evidence"))
                .supportingRequirementIds(supportingIds.toArray(UUID[]::new))
                .confidence(node.has("confidence") ? node.get("confidence").asDouble(0.0) : 0.0)
                .suggestion(getNodeText(node, "suggestion"))
                .build();
    }

    private String getNodeText(JsonNode node, String field) {
        return node.has(field) && !node.get(field).isNull()
                ? node.get(field).asText()
                : "";
    }

}
