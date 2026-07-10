package com.autoarchai.service;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementRelationshipDto;
import com.autoarchai.dto.RequirementSectionDto;
import com.autoarchai.entity.Document;
import com.autoarchai.entity.Project;
import com.autoarchai.entity.User;
import com.autoarchai.exception.ProjectNotFoundException;
import com.autoarchai.reasoning.context.ContextBuilder;
import com.autoarchai.reasoning.dto.ReasoningResultDto;
import com.autoarchai.reasoning.dto.RequirementSummaryDto;
import com.autoarchai.reasoning.engine.ReasoningResult;
import com.autoarchai.reasoning.engine.RequirementReasoningEngine;
import com.autoarchai.reasoning.entity.ObservationType;
import com.autoarchai.reasoning.entity.ReasoningObservation;
import com.autoarchai.reasoning.entity.ReasoningSession;
import com.autoarchai.reasoning.entity.ValidationStatus;
import com.autoarchai.reasoning.exception.DocumentNotParsedException;
import com.autoarchai.reasoning.provider.AIProviderFactory;
import com.autoarchai.reasoning.provider.MockAIProvider;
import com.autoarchai.reasoning.prompt.PromptEngine;
import com.autoarchai.reasoning.repository.ReasoningObservationRepository;
import com.autoarchai.reasoning.repository.ReasoningSessionRepository;
import com.autoarchai.reasoning.validation.EngineeringValidator;
import com.autoarchai.repository.DocumentRepository;
import com.autoarchai.repository.ProjectRepository;
import com.autoarchai.repository.RequirementRepository;
import com.autoarchai.repository.RequirementSectionRepository;
import com.autoarchai.repository.RequirementKeywordRepository;
import com.autoarchai.repository.RequirementRelationshipRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReasoningServiceTest {

    @Mock
    private ReasoningSessionRepository sessionRepository;
    @Mock
    private ReasoningObservationRepository observationRepository;
    @Mock
    private RequirementRepository requirementRepository;
    @Mock
    private RequirementSectionRepository sectionRepository;
    @Mock
    private RequirementRelationshipRepository relationshipRepository;
    @Mock
    private DocumentRepository documentRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private RequirementService requirementService;
    @Mock
    private RequirementKeywordRepository keywordRepository;

    private ReasoningService reasoningService;
    private RequirementReasoningEngine reasoningEngine;

    private UUID projectId;
    private UUID documentId;
    private UUID userId;
    private User user;
    private Project project;
    private Document document;
    private UUID requirementId;

    @Captor
    private ArgumentCaptor<ReasoningSession> sessionCaptor;
    @Captor
    private ArgumentCaptor<ReasoningObservation> observationCaptor;

    @BeforeEach
    void setUp() {
        MockAIProvider mockProvider = new MockAIProvider();
        mockProvider.init();
        AIProviderFactory factory = new AIProviderFactory(List.of(mockProvider));
        ContextBuilder contextBuilder = new ContextBuilder();
        PromptEngine promptEngine = new PromptEngine();
        EngineeringValidator validator = new EngineeringValidator();
        ObjectMapper objectMapper = new ObjectMapper();

        reasoningEngine = new RequirementReasoningEngine(
                promptEngine, contextBuilder, factory, validator, objectMapper);

        reasoningService = new ReasoningService(
                reasoningEngine, validator, sessionRepository, observationRepository,
                requirementService, documentRepository, projectRepository,
                requirementRepository, sectionRepository, relationshipRepository, keywordRepository);

        projectId = UUID.randomUUID();
        documentId = UUID.randomUUID();
        userId = UUID.randomUUID();
        requirementId = UUID.randomUUID();

        user = new User();
        user.setId(userId);

        project = new Project();
        project.setId(projectId);
        project.setOwner(user);

        document = new Document();
        document.setId(documentId);
        document.setProject(project);
    }

    @Test
    void shouldThrowWhenProjectNotFound() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThrows(ProjectNotFoundException.class, () ->
                reasoningService.reasonDocument(documentId, projectId, userId, "mock", "requirement-analysis"));
    }

    @Test
    void shouldThrowWhenDocumentNotParsed() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(documentRepository.findByIdAndProjectId(documentId, projectId)).thenReturn(Optional.of(document));
        when(requirementRepository.findByDocumentId(documentId)).thenReturn(List.of());

        assertThrows(DocumentNotParsedException.class, () ->
                reasoningService.reasonDocument(documentId, projectId, userId, "mock", "requirement-analysis"));
    }

    @Test
    void shouldReturnEmptyIssuesWhenNoSessions() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(sessionRepository.findByDocumentIdAndProjectIdOrderByCreatedAtDesc(documentId, projectId))
                .thenReturn(List.of());

        var issues = reasoningService.getReasoningIssues(documentId, projectId, userId);
        assertTrue(issues.isEmpty());
    }

    @Test
    void shouldReturnSummary() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(requirementRepository.findByDocumentId(documentId)).thenReturn(List.of());
        when(sessionRepository.findByDocumentIdAndProjectIdOrderByCreatedAtDesc(documentId, projectId))
                .thenReturn(List.of());

        RequirementSummaryDto summary = reasoningService.getReasoningSummary(
                documentId, projectId, userId);

        assertNotNull(summary);
        assertEquals(0, summary.totalRequirements());
        assertEquals(0, summary.totalIssues());
    }

}
