package com.autoarchai.service;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementRelationshipDto;
import com.autoarchai.dto.RequirementSectionDto;
import com.autoarchai.entity.Document;
import com.autoarchai.entity.Project;
import com.autoarchai.exception.DocumentNotFoundException;
import com.autoarchai.exception.ProjectNotFoundException;
import com.autoarchai.exception.UnauthorizedProjectAccessException;
import com.autoarchai.repository.DocumentRepository;
import com.autoarchai.repository.ProjectRepository;
import com.autoarchai.repository.RequirementKeywordRepository;
import com.autoarchai.repository.RequirementRelationshipRepository;
import com.autoarchai.repository.RequirementRepository;
import com.autoarchai.repository.RequirementSectionRepository;
import com.autoarchai.reasoning.dto.ReasoningResultDto;
import com.autoarchai.reasoning.dto.ReasoningSessionDto;
import com.autoarchai.reasoning.dto.RequirementAmbiguityDto;
import com.autoarchai.reasoning.dto.RequirementConflictDto;
import com.autoarchai.reasoning.dto.RequirementDuplicateDto;
import com.autoarchai.reasoning.dto.RequirementIssueDto;
import com.autoarchai.reasoning.dto.RequirementSummaryDto;
import com.autoarchai.reasoning.engine.ReasoningResult;
import com.autoarchai.reasoning.engine.RequirementReasoningEngine;
import com.autoarchai.reasoning.entity.ObservationType;
import com.autoarchai.reasoning.entity.ReasoningObservation;
import com.autoarchai.reasoning.entity.ReasoningSession;
import com.autoarchai.reasoning.exception.DocumentNotParsedException;
import com.autoarchai.reasoning.repository.ReasoningObservationRepository;
import com.autoarchai.reasoning.repository.ReasoningSessionRepository;
import com.autoarchai.reasoning.validation.EngineeringValidator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReasoningService {

    private final RequirementReasoningEngine reasoningEngine;
    private final EngineeringValidator engineeringValidator;
    private final ReasoningSessionRepository sessionRepository;
    private final ReasoningObservationRepository observationRepository;
    private final RequirementService requirementService;
    private final DocumentRepository documentRepository;
    private final ProjectRepository projectRepository;
    private final RequirementRepository requirementRepository;
    private final RequirementSectionRepository sectionRepository;
    private final RequirementRelationshipRepository relationshipRepository;
    private final RequirementKeywordRepository keywordRepository;

    @Transactional
    public ReasoningResultDto reasonDocument(UUID documentId, UUID projectId, UUID userId,
                                              String provider, String promptTemplate) {
        verifyProjectOwnership(projectId, userId);

        Document document = documentRepository.findByIdAndProjectId(documentId, projectId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId, projectId));

        List<RequirementDto> requirements = requirementRepository.findByDocumentId(documentId).stream()
                .map(r -> requirementService.toRequirementDto(r))
                .toList();

        if (requirements.isEmpty()) {
            throw new DocumentNotParsedException(documentId);
        }

        List<RequirementSectionDto> sections = sectionRepository.findByDocumentIdOrderBySectionLevelAscSectionNumberAsc(documentId)
                .stream()
                .map(s -> requirementService.toSectionDto(s))
                .toList();

        List<RequirementRelationshipDto> relationships = relationshipRepository.findByDocumentId(documentId)
                .stream()
                .map(r -> requirementService.toRelationshipDto(r))
                .toList();

        ParseResultDto parseResult = ParseResultDto.builder()
                .sectionCount(sections.size())
                .requirementCount(requirements.size())
                .relationshipCount(relationships.size())
                .keywordCount(0)
                .sections(sections)
                .requirements(requirements)
                .relationships(relationships)
                .build();

        ReasoningResult result = reasoningEngine.reason(
                documentId, projectId, parseResult, provider, promptTemplate);

        ReasoningSession savedSession = sessionRepository.save(result.session());

        List<ReasoningObservation> savedObservations = result.observations().stream()
                .map(obs -> {
                    ReasoningObservation persistObs = ReasoningObservation.builder()
                            .sessionId(savedSession.getId())
                            .requirementId(obs.getRequirementId())
                            .observationType(obs.getObservationType())
                            .title(obs.getTitle())
                            .description(obs.getDescription())
                            .reason(obs.getReason())
                            .evidence(obs.getEvidence())
                            .supportingRequirementIds(obs.getSupportingRequirementIds())
                            .confidence(obs.getConfidence())
                            .suggestion(obs.getSuggestion())
                            .build();
                    return observationRepository.save(persistObs);
                })
                .toList();

        log.info("Reasoning session {} saved with {} observations for document {}",
                savedSession.getId(), savedObservations.size(), documentId);

        return toReasoningResultDto(savedSession, savedObservations);
    }

    public List<ReasoningSessionDto> getReasoningHistory(UUID documentId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        List<ReasoningSession> sessions = sessionRepository
                .findByDocumentIdAndProjectIdOrderByCreatedAtDesc(documentId, projectId);

        return sessions.stream()
                .map(session -> {
                    long count = observationRepository.countBySessionId(session.getId());
                    return toSessionDto(session, (int) count);
                })
                .toList();
    }

    public ReasoningResultDto getReasoningResult(UUID documentId, UUID sessionId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);

        ReasoningSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Reasoning session not found: " + sessionId));

        List<ReasoningObservation> observations = observationRepository
                .findBySessionIdOrderByCreatedAtAsc(sessionId);

        return toReasoningResultDto(session, observations);
    }

    public List<RequirementIssueDto> getReasoningIssues(UUID documentId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        return getLatestObservations(documentId, projectId).stream()
                .map(this::toIssueDto)
                .filter(i -> i.type().equals("MISSING_REQUIREMENT")
                        || i.type().equals("INCOMPLETE_REQUIREMENT")
                        || i.type().equals("INCONSISTENT_REQUIREMENT"))
                .toList();
    }

    public List<RequirementAmbiguityDto> getReasoningAmbiguities(UUID documentId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        return getLatestObservationsByType(documentId, projectId, ObservationType.AMBIGUOUS_REQUIREMENT)
                .stream()
                .map(this::toAmbiguityDto)
                .toList();
    }

    public List<RequirementDuplicateDto> getReasoningDuplicates(UUID documentId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        return getLatestObservationsByType(documentId, projectId, ObservationType.DUPLICATE_REQUIREMENT)
                .stream()
                .map(this::toDuplicateDto)
                .toList();
    }

    public List<RequirementConflictDto> getReasoningConflicts(UUID documentId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);
        return getLatestObservationsByType(documentId, projectId, ObservationType.CONFLICTING_REQUIREMENT)
                .stream()
                .map(this::toConflictDto)
                .toList();
    }

    public RequirementSummaryDto getReasoningSummary(UUID documentId, UUID projectId, UUID userId) {
        verifyProjectOwnership(projectId, userId);

        List<RequirementDto> requirements = requirementRepository.findByDocumentId(documentId).stream()
                .map(r -> requirementService.toRequirementDto(r))
                .toList();

        List<ReasoningSession> sessions = sessionRepository
                .findByDocumentIdAndProjectIdOrderByCreatedAtDesc(documentId, projectId);

        ReasoningSession latestSession = sessions.isEmpty() ? null : sessions.getFirst();

        List<RequirementIssueDto> allIssues = latestSession != null
                ? getLatestObservations(documentId, projectId).stream()
                    .map(this::toIssueDto)
                    .toList()
                : List.of();

        Map<String, Long> typeCount = requirements.stream()
                .collect(Collectors.groupingBy(RequirementDto::requirementType, Collectors.counting()));

        Map<String, Integer> issuesByType = allIssues.stream()
                .collect(Collectors.groupingBy(RequirementIssueDto::type, Collectors.summingInt(i -> 1)));

        double avgConfidence = requirements.stream()
                .mapToDouble(r -> r.confidenceScore() != null ? r.confidenceScore() : 0.0)
                .average()
                .orElse(0.0);

        return RequirementSummaryDto.builder()
                .totalRequirements(requirements.size())
                .functionalCount(typeCount.getOrDefault("FUNCTIONAL", 0L).intValue())
                .nonFunctionalCount(typeCount.getOrDefault("NON_FUNCTIONAL", 0L).intValue())
                .businessRuleCount(typeCount.getOrDefault("BUSINESS", 0L).intValue())
                .constraintCount(typeCount.getOrDefault("CONSTRAINT", 0L).intValue())
                .externalInterfaceCount(typeCount.getOrDefault("EXTERNAL_INTERFACE", 0L).intValue())
                .totalIssues(allIssues.size())
                .issuesByType(issuesByType)
                .averageConfidence(avgConfidence)
                .latestSessionId(latestSession != null ? latestSession.getId().toString() : null)
                .validated(latestSession != null
                        && latestSession.getValidationStatus() == com.autoarchai.reasoning.entity.ValidationStatus.PASSED)
                .build();
    }

    public RequirementDto toRequirementDto(com.autoarchai.entity.Requirement req) {
        return requirementService.toRequirementDto(req);
    }

    public RequirementSectionDto toSectionDto(com.autoarchai.entity.RequirementSection section) {
        return requirementService.toSectionDto(section);
    }

    public RequirementRelationshipDto toRelationshipDto(com.autoarchai.entity.RequirementRelationship rel) {
        return requirementService.toRelationshipDto(rel);
    }

    private List<ReasoningObservation> getLatestObservations(UUID documentId, UUID projectId) {
        List<ReasoningSession> sessions = sessionRepository
                .findByDocumentIdAndProjectIdOrderByCreatedAtDesc(documentId, projectId);
        if (sessions.isEmpty()) {
            return List.of();
        }
        return observationRepository.findBySessionIdOrderByCreatedAtAsc(sessions.getFirst().getId());
    }

    private List<ReasoningObservation> getLatestObservationsByType(
            UUID documentId, UUID projectId, ObservationType type) {
        List<ReasoningSession> sessions = sessionRepository
                .findByDocumentIdAndProjectIdOrderByCreatedAtDesc(documentId, projectId);
        if (sessions.isEmpty()) {
            return List.of();
        }
        return observationRepository.findBySessionIdAndObservationTypeOrderByCreatedAtAsc(
                sessions.getFirst().getId(), type);
    }

    private ReasoningResultDto toReasoningResultDto(
            ReasoningSession session, List<ReasoningObservation> observations) {
        return ReasoningResultDto.builder()
                .sessionId(session.getId())
                .documentId(session.getDocumentId())
                .projectId(session.getProjectId())
                .aiProvider(session.getAiProvider())
                .promptVersion(session.getPromptVersion())
                .processingTimeMs(session.getProcessingTimeMs())
                .tokenUsage(session.getTokenUsage() != null ? session.getTokenUsage() : 0)
                .validated(session.getValidationStatus() == com.autoarchai.reasoning.entity.ValidationStatus.PASSED)
                .requirementsAnalyzed(session.getRequirementsInputCount())
                .observations(observations.stream().map(this::toIssueDto).toList())
                .build();
    }

    private RequirementIssueDto toIssueDto(ReasoningObservation obs) {
        return RequirementIssueDto.builder()
                .id(obs.getId())
                .requirementId(obs.getRequirementId())
                .type(obs.getObservationType().name())
                .title(obs.getTitle())
                .description(obs.getDescription())
                .reason(obs.getReason())
                .evidence(obs.getEvidence())
                .supportingRequirementIds(obs.getSupportingRequirementIds() != null
                        ? Arrays.asList(obs.getSupportingRequirementIds())
                        : List.of())
                .confidence(obs.getConfidence())
                .suggestion(obs.getSuggestion())
                .build();
    }

    private RequirementAmbiguityDto toAmbiguityDto(ReasoningObservation obs) {
        return RequirementAmbiguityDto.builder()
                .id(obs.getId())
                .requirementId(obs.getRequirementId())
                .title(obs.getTitle())
                .description(obs.getDescription())
                .reason(obs.getReason())
                .evidence(obs.getEvidence())
                .confidence(obs.getConfidence())
                .suggestion(obs.getSuggestion())
                .build();
    }

    private RequirementDuplicateDto toDuplicateDto(ReasoningObservation obs) {
        List<UUID> ids = obs.getSupportingRequirementIds() != null
                ? Arrays.asList(obs.getSupportingRequirementIds())
                : List.of();
        return RequirementDuplicateDto.builder()
                .id(obs.getId())
                .requirementIds(ids)
                .title(obs.getTitle())
                .description(obs.getDescription())
                .reason(obs.getReason())
                .evidence(obs.getEvidence())
                .confidence(obs.getConfidence())
                .suggestion(obs.getSuggestion())
                .build();
    }

    private RequirementConflictDto toConflictDto(ReasoningObservation obs) {
        List<UUID> ids = obs.getSupportingRequirementIds() != null
                ? Arrays.asList(obs.getSupportingRequirementIds())
                : List.of();
        return RequirementConflictDto.builder()
                .id(obs.getId())
                .requirementIds(ids)
                .title(obs.getTitle())
                .description(obs.getDescription())
                .reason(obs.getReason())
                .evidence(obs.getEvidence())
                .confidence(obs.getConfidence())
                .suggestion(obs.getSuggestion())
                .build();
    }

    private ReasoningSessionDto toSessionDto(ReasoningSession session, int observationCount) {
        return ReasoningSessionDto.builder()
                .id(session.getId())
                .documentId(session.getDocumentId())
                .projectId(session.getProjectId())
                .promptVersion(session.getPromptVersion())
                .aiProvider(session.getAiProvider())
                .processingTimeMs(session.getProcessingTimeMs())
                .tokenUsage(session.getTokenUsage())
                .requirementsInputCount(session.getRequirementsInputCount())
                .validationStatus(session.getValidationStatus().name())
                .observationCount(observationCount)
                .createdAt(session.getCreatedAt())
                .build();
    }

    private void verifyProjectOwnership(UUID projectId, UUID userId) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException(projectId, userId);
        }
    }

}
