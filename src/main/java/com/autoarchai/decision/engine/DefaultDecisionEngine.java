package com.autoarchai.decision.engine;

import com.autoarchai.decision.config.DecisionEngineProperties;
import com.autoarchai.decision.dto.*;
import com.autoarchai.decision.entity.*;
import com.autoarchai.decision.exception.DecisionException;
import com.autoarchai.decision.knowledge.KnowledgeBase;
import com.autoarchai.decision.knowledge.KnowledgeEntry;
import com.autoarchai.decision.repository.ArchitectureDecisionRepository;
import com.autoarchai.decision.repository.DecisionHistoryRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service("esadeDecisionEngine")
@RequiredArgsConstructor
@Slf4j
public class DefaultDecisionEngine implements DecisionEngine {

    private final RuleEngine ruleEngine;
    private final ConflictResolver conflictResolver;
    private final ExplanationEngine explanationEngine;
    private final KnowledgeBase knowledgeBase;
    private final ArchitectureDecisionRepository decisionRepository;
    private final DecisionHistoryRepository historyRepository;
    private final ObjectMapper objectMapper;
    private final DecisionEngineProperties properties;

    @Override
    @Transactional
    public List<ArchitectureDecisionDto> generateDecisions(UUID projectId, DecisionRequest request) {
        Map<String, Object> context = buildContext(request);
        RuleEvaluationResult.EvaluationSummary ruleResults = ruleEngine.evaluate(context);

        List<ArchitectureDecisionDto> decisions = new ArrayList<>();

        for (RuleEvaluationResult matched : ruleResults.matchedRules()) {
            KnowledgeEntry knowledge = findKnowledgeForRecommendation(matched.recommendation());
            String aiObservation = findAiObservation(request, matched.recommendation());

            DecisionPriority priority = mapPriority(matched.priority());

            ConflictResolutionResult conflict = null;
            if (aiObservation != null && !aiObservation.isEmpty()) {
                conflict = conflictResolver.resolve(matched.recommendation(), aiObservation, priority);
            }

            String decisionId = generateDecisionId(matched.recommendation(), projectId);

            double confidence = calculateConfidence(matched, conflict, knowledge);
            String reason = buildReason(matched, knowledge, conflict);

            ArchitectureDecision decision = ArchitectureDecision.builder()
                    .projectId(projectId)
                    .decisionId(decisionId)
                    .decisionName(formatDecisionName(matched.recommendation()))
                    .reason(reason)
                    .supportingRequirements(formatRequirements(request.getRequirements(), matched))
                    .supportingRules(matched.ruleId() + ": " + matched.rationale())
                    .supportingAiObservation(aiObservation)
                    .confidence(confidence)
                    .priority(priority)
                    .status(DecisionStatus.PROPOSED)
                    .conflictResolutionNote(conflict != null ? conflict.resolutionReason() : null)
                    .version(1)
                    .build();

            ArchitectureDecision saved = decisionRepository.save(decision);
            saveHistoryEntry(decisionId, projectId, 1, saved, DecisionHistoryEntry.ChangeType.CREATED);
            decisions.add(toDto(saved));
        }

        log.info("Generated {} architecture decisions for project {}", decisions.size(), projectId);
        return decisions;
    }

    @Override
    public List<ArchitectureDecisionDto> getDecisions(UUID projectId) {
        return decisionRepository.findByProjectIdAndSupersededByIsNullOrderByCreatedAtDesc(projectId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public Optional<ArchitectureDecisionDto> getDecisionById(UUID id) {
        return decisionRepository.findById(id).map(this::toDto);
    }

    @Override
    public List<ArchitectureDecisionDto> getDecisionHistory(String decisionId) {
        return decisionRepository.findByDecisionIdOrderByVersionAsc(decisionId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public DecisionCompareResult compareDecisions(UUID projectId) {
        List<DecisionHistoryEntry> history = historyRepository.findByProjectIdOrderByCreatedAtAsc(projectId);
        if (history.size() < 2) {
            return DecisionCompareResult.builder()
                    .added(List.of())
                    .removed(List.of())
                    .modified(List.of())
                    .olderVersion(history.isEmpty() ? 0 : history.getFirst().getVersion())
                    .newerVersion(history.isEmpty() ? 0 : history.getLast().getVersion())
                    .build();
        }

        DecisionHistoryEntry older = history.get(history.size() - 2);
        DecisionHistoryEntry newer = history.getLast();

        List<ArchitectureDecisionDto> olderDecisions = parseSnapshot(older.getSnapshot());
        List<ArchitectureDecisionDto> newerDecisions = parseSnapshot(newer.getSnapshot());

        Set<String> olderIds = olderDecisions.stream().map(ArchitectureDecisionDto::decisionId).collect(Collectors.toSet());
        Set<String> newerIds = newerDecisions.stream().map(ArchitectureDecisionDto::decisionId).collect(Collectors.toSet());

        List<ArchitectureDecisionDto> added = newerDecisions.stream()
                .filter(d -> !olderIds.contains(d.decisionId()))
                .toList();
        List<ArchitectureDecisionDto> removed = olderDecisions.stream()
                .filter(d -> !newerIds.contains(d.decisionId()))
                .toList();

        Map<String, ArchitectureDecisionDto> olderMap = olderDecisions.stream()
                .collect(Collectors.toMap(ArchitectureDecisionDto::decisionId, d -> d));
        Map<String, ArchitectureDecisionDto> newerMap = newerDecisions.stream()
                .collect(Collectors.toMap(ArchitectureDecisionDto::decisionId, d -> d));

        List<DecisionCompareResult.ModifiedDecision> modified = newerIds.stream()
                .filter(olderIds::contains)
                .filter(id -> !olderMap.get(id).equals(newerMap.get(id)))
                .map(id -> new DecisionCompareResult.ModifiedDecision(id, olderMap.get(id), newerMap.get(id)))
                .toList();

        return DecisionCompareResult.builder()
                .added(added)
                .removed(removed)
                .modified(modified)
                .olderVersion(older.getVersion())
                .newerVersion(newer.getVersion())
                .build();
    }

    @Override
    public DecisionExplanation explainDecision(String decisionId, UUID projectId) {
        ArchitectureDecision decision = decisionRepository.findByDecisionIdAndProjectId(decisionId, projectId)
                .orElseThrow(() -> new DecisionException("Decision not found: " + decisionId));

        return explanationEngine.explain(decision, knowledgeBase);
    }

    private Map<String, Object> buildContext(DecisionRequest request) {
        Map<String, Object> context = new HashMap<>();
        if (request.getRequirements() != null) {
            for (DecisionRequest.RequirementInput req : request.getRequirements()) {
                context.put("requirements." + req.getId(), req);
                if (req.getDescription() != null) {
                    String desc = req.getDescription().toLowerCase();
                    context.put("requirements.real_time_messaging", desc.contains("real-time") || desc.contains("messaging"));
                    context.put("requirements.async_processing", desc.contains("async") || desc.contains("event"));
                    context.put("requirements.financial_transactions", desc.contains("financial") || desc.contains("transaction"));
                    context.put("requirements.high_availability", desc.contains("availability") || desc.contains("high-availability"));
                    context.put("requirements.pii_data", desc.contains("pii") || desc.contains("personal") || desc.contains("sensitive"));
                    context.put("requirements.high_write_throughput", desc.contains("write") || desc.contains("throughput"));
                    context.put("requirements.read_heavy", desc.contains("read") || desc.contains("query"));
                    context.put("requirements.zero_downtime", desc.contains("zero-downtime") || desc.contains("downtime"));
                    context.put("requirements.strong_consistency", desc.contains("consistency") || desc.contains("acid"));
                    context.put("requirements.event_notification", desc.contains("notification") || desc.contains("event"));
                    context.put("requirements.third_party_access", desc.contains("third-party") || desc.contains("oauth") || desc.contains("api access"));
                }
                if (req.getPriority() != null) {
                    String p = req.getPriority().toLowerCase();
                    context.put("requirements.high_availability", p.contains("critical") || p.contains("high") || context.containsKey("requirements.high_availability"));
                }
            }
        }

        try {
            String usersStr = extractUserCount(request);
            if (usersStr != null) {
                context.put("requirements.users", Long.parseLong(usersStr));
            }
        } catch (NumberFormatException ignored) {}

        context.put("requirements.team_count", extractTeamCount(request));

        if (request.getBusinessRules() != null) {
            for (String rule : request.getBusinessRules()) {
                String lower = rule.toLowerCase();
                if (lower.contains("independent deployment")) context.put("requirements.independent_deployment", true);
                if (lower.contains("microservice")) context.put("requirements.microservices", true);
                if (lower.contains("auto-scaling") || lower.contains("autoscaling")) context.put("requirements.auto_scaling", true);
                if (lower.contains("sso") || lower.contains("single sign-on")) context.put("requirements.sso", true);
                if (lower.contains("disaster recovery")) context.put("requirements.disaster_recovery", true);
                if (lower.contains("multi-region") || lower.contains("multiregion")) context.put("requirements.multi_region", true);
                if (lower.contains("pci") || lower.contains("compliance")) context.put("requirements.pci_compliance", true);
                if (lower.contains("unstructured data")) context.put("requirements.unstructured_data", true);
                if (lower.contains("read/write") || lower.contains("read write")) context.put("requirements.read_write_separation", true);
                if (lower.contains("broadcast")) context.put("requirements.broadcast", true);
            }
        }

        return context;
    }

    private String extractUserCount(DecisionRequest request) {
        if (request.getContext() != null && request.getContext().containsKey("users")) {
            return request.getContext().get("users");
        }
        return null;
    }

    private int extractTeamCount(DecisionRequest request) {
        if (request.getContext() != null && request.getContext().containsKey("teamCount")) {
            try {
                return Integer.parseInt(request.getContext().get("teamCount"));
            } catch (NumberFormatException ignored) {}
        }
        return 1;
    }

    private KnowledgeEntry findKnowledgeForRecommendation(String recommendation) {
        String key = switch (recommendation) {
            case "horizontal_scaling" -> "DEPLOY-MICROSERVICES";
            case "vertical_scaling" -> "DEPLOY-MONOLITH";
            case "event_driven_architecture" -> "ARCH-EVENT-DRIVEN";
            case "microservices_architecture" -> "ARCH-MICROSERVICES";
            case "layered_architecture" -> "ARCH-LAYERED";
            case "load_balancer" -> "DEPLOY-CONTAINER-ORCH";
            case "multi_region_deployment" -> "DEPLOY-BLUE-GREEN";
            case "acid_database" -> "DB-RELATIONAL";
            case "nosql_database" -> "DB-DOCUMENT";
            case "distributed_cache" -> "CACHE-DISTRIBUTED";
            case "encryption_at_rest_and_in_transit" -> "SEC-JWT";
            case "oauth2_authentication" -> "SEC-OAUTH2";
            case "container_orchestration" -> "DEPLOY-CONTAINER-ORCH";
            case "blue_green_deployment" -> "DEPLOY-BLUE-GREEN";
            case "publish_subscribe_messaging" -> "MSG-PUBSUB";
            case "cqrs_pattern" -> "ARCH-CQRS";
            default -> null;
        };
        return key != null ? knowledgeBase.getEntry(key) : null;
    }

    private String findAiObservation(DecisionRequest request, String recommendation) {
        if (request.getAiObservations() != null) {
            for (String obs : request.getAiObservations()) {
                if (obs.toLowerCase().contains(recommendation.replace("_", " ").toLowerCase())) {
                    return obs;
                }
            }
        }
        return null;
    }

    private ConflictResolutionResult createDefaultResolution(String ruleRec, double confidence) {
        return ConflictResolutionResult.builder()
                .decisionId("auto-" + UUID.randomUUID())
                .ruleRecommendation(ruleRec)
                .aiRecommendation(null)
                .conflictExists(false)
                .ruleSelected(true)
                .resolutionReason("No AI input available")
                .finalConfidence(confidence)
                .build();
    }

    private DecisionPriority mapPriority(int rulePriority) {
        var pt = properties.getPriorityThresholds();
        if (rulePriority >= pt.getCritical()) return DecisionPriority.CRITICAL;
        if (rulePriority >= pt.getHigh()) return DecisionPriority.HIGH;
        if (rulePriority >= pt.getMedium()) return DecisionPriority.MEDIUM;
        return DecisionPriority.LOW;
    }

    private double calculateConfidence(RuleEvaluationResult matched, ConflictResolutionResult conflict,
                                        KnowledgeEntry knowledge) {
        var cw = properties.getConfidenceWeights();
        double base = matched.priority() / 100.0;
        if (conflict != null && conflict.conflictExists() && !conflict.ruleSelected()) {
            base *= cw.getAiReduction();
        }
        if (knowledge != null) {
            base = Math.min(1.0, base + cw.getKnowledgeBonus());
        }
        return Math.round(base * 100.0) / 100.0;
    }

    private String buildReason(RuleEvaluationResult matched, KnowledgeEntry knowledge,
                                ConflictResolutionResult conflict) {
        StringBuilder sb = new StringBuilder();
        sb.append("Rule '").append(matched.ruleId()).append("' matched: ").append(matched.rationale());
        if (knowledge != null) {
            sb.append(" | Pattern: ").append(knowledge.name());
        }
        if (conflict != null && conflict.conflictExists()) {
            sb.append(" | Conflict resolved: ").append(conflict.resolutionReason());
        }
        return sb.toString();
    }

    private String formatDecisionName(String recommendation) {
        return Arrays.stream(recommendation.split("_"))
                .map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1))
                .collect(Collectors.joining(" "));
    }

    private String formatRequirements(List<DecisionRequest.RequirementInput> requirements,
                                       RuleEvaluationResult matched) {
        if (requirements == null || requirements.isEmpty()) return "";
        return requirements.stream()
                .map(r -> r.getId() + ": " + (r.getTitle() != null ? r.getTitle() : ""))
                .collect(Collectors.joining(", "));
    }

    private String generateDecisionId(String recommendation, UUID projectId) {
        String prefix = "DEC";
        String shortProject = projectId.toString().substring(0, 8);
        return prefix + "-" + shortProject + "-" + recommendation.toUpperCase();
    }

    private void saveHistoryEntry(String decisionId, UUID projectId, int version,
                                   ArchitectureDecision decision, DecisionHistoryEntry.ChangeType changeType) {
        try {
            String snapshot = objectMapper.writeValueAsString(toDto(decision));
            DecisionHistoryEntry entry = DecisionHistoryEntry.builder()
                    .decisionId(decisionId)
                    .projectId(projectId)
                    .version(version)
                    .snapshot(snapshot)
                    .changeType(changeType)
                    .build();
            historyRepository.save(entry);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize decision snapshot", e);
        }
    }

    private ArchitectureDecisionDto toDto(ArchitectureDecision d) {
        return ArchitectureDecisionDto.builder()
                .id(d.getId())
                .decisionId(d.getDecisionId())
                .decisionName(d.getDecisionName())
                .reason(d.getReason())
                .supportingRequirements(d.getSupportingRequirements())
                .supportingRules(d.getSupportingRules())
                .supportingAiObservation(d.getSupportingAiObservation())
                .confidence(d.getConfidence())
                .priority(d.getPriority().name())
                .status(d.getStatus().name())
                .conflictResolutionNote(d.getConflictResolutionNote())
                .version(d.getVersion())
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }

    private List<ArchitectureDecisionDto> parseSnapshot(String snapshot) {
        try {
            return objectMapper.readValue(snapshot,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, ArchitectureDecisionDto.class));
        } catch (Exception e) {
            log.warn("Failed to parse decision snapshot", e);
            return List.of();
        }
    }
}
