package com.autoarchai.service;

import com.autoarchai.dto.ParseResultDto;
import com.autoarchai.dto.RequirementDto;
import com.autoarchai.dto.RequirementSectionDto;
import com.autoarchai.entity.Project;
import com.autoarchai.entity.User;
import com.autoarchai.exception.ProjectNotFoundException;
import com.autoarchai.exception.UnauthorizedProjectAccessException;
import com.autoarchai.parser.RequirementParser;
import com.autoarchai.repository.DocumentRepository;
import com.autoarchai.repository.DocumentVersionRepository;
import com.autoarchai.repository.ProjectRepository;
import com.autoarchai.repository.RequirementKeywordRepository;
import com.autoarchai.repository.RequirementRelationshipRepository;
import com.autoarchai.repository.RequirementRepository;
import com.autoarchai.repository.RequirementSectionRepository;
import com.autoarchai.storage.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RequirementServiceTest {

    @Mock private RequirementParser requirementParser;
    @Mock private RequirementRepository requirementRepository;
    @Mock private RequirementSectionRepository sectionRepository;
    @Mock private RequirementRelationshipRepository relationshipRepository;
    @Mock private RequirementKeywordRepository keywordRepository;
    @Mock private DocumentRepository documentRepository;
    @Mock private DocumentVersionRepository documentVersionRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private StorageService storageService;

    @InjectMocks
    private RequirementService requirementService;

    private UUID projectId;
    private UUID userId;
    private Project project;
    private User user;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        userId = UUID.randomUUID();

        user = User.builder().id(userId).build();

        project = Project.builder()
                .id(projectId)
                .owner(user)
                .build();
    }

    @Test
    void getProjectRequirements_unauthorizedAccess_throwsException() {
        UUID otherUserId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() ->
                requirementService.getProjectRequirements(projectId, otherUserId))
                .isInstanceOf(UnauthorizedProjectAccessException.class);
    }

    @Test
    void getProjectRequirements_projectNotFound_throwsException() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                requirementService.getProjectRequirements(projectId, userId))
                .isInstanceOf(ProjectNotFoundException.class);
    }

    @Test
    void getDocumentSections_unauthorizedAccess_throwsException() {
        UUID documentId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        var document = com.autoarchai.entity.Document.builder()
                .id(documentId)
                .project(project)
                .build();

        when(documentRepository.findById(documentId)).thenReturn(Optional.of(document));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() ->
                requirementService.getDocumentSections(documentId, otherUserId))
                .isInstanceOf(UnauthorizedProjectAccessException.class);
    }

    @Test
    void getProjectRequirements_success() {
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(requirementRepository.findByProjectId(projectId)).thenReturn(List.of());

        var result = requirementService.getProjectRequirements(projectId, userId);

        org.assertj.core.api.Assertions.assertThat(result).isEmpty();
    }
}
