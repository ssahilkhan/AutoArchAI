package com.autoarchai.service;

import com.autoarchai.dto.DocumentUploadResponse;
import com.autoarchai.entity.AccountStatus;
import com.autoarchai.entity.Project;
import com.autoarchai.entity.ProjectStatus;
import com.autoarchai.entity.Role;
import com.autoarchai.entity.User;
import com.autoarchai.repository.DocumentMetadataRepository;
import com.autoarchai.repository.DocumentRepository;
import com.autoarchai.repository.DocumentVersionRepository;
import com.autoarchai.repository.ProjectRepository;
import com.autoarchai.repository.UserRepository;
import com.autoarchai.storage.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DocumentServiceIntegrationTest {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @MockitoBean
    private StorageService storageService;

    private User owner;
    private Project project;

    @BeforeEach
    void setUp() {
        when(storageService.store(any(InputStream.class), anyString(), anyLong()))
                .thenReturn("/mock/path/file.pdf");
        when(storageService.loadAsResource(anyString()))
                .thenReturn(new org.springframework.core.io.ByteArrayResource("test".getBytes()));

        owner = userRepository.save(User.builder()
                .firstName("Doc")
                .lastName("Owner")
                .email("doc-owner-int@test.com")
                .password("encoded")
                .role(Role.ROLE_USER)
                .accountStatus(AccountStatus.ACTIVE)
                .emailVerified(false)
                .build());

        project = projectRepository.save(Project.builder()
                .owner(owner)
                .projectName("Integration Test Project")
                .projectStatus(ProjectStatus.DRAFT)
                .build());
    }

    @Test
    void uploadAndRetrieveDocument() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "Hello world content".getBytes());

        DocumentUploadResponse response = documentService.uploadDocument(project.getId(), file, owner.getId());

        assertThat(response.getOriginalFilename()).isEqualTo("test.txt");
        assertThat(response.getFileExtension()).isEqualTo("txt");
        assertThat(response.getVersionNumber()).isEqualTo(1);
        assertThat(response.getStatus()).isEqualTo("STORED");

        var documents = documentService.getProjectDocuments(project.getId(), owner.getId());
        assertThat(documents).hasSize(1);
        assertThat(documents.get(0).getOriginalFilename()).isEqualTo("test.txt");
    }

    @Test
    void uploadMultipleVersions() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "v1.txt", "text/plain", "Version 1".getBytes());

        DocumentUploadResponse v1 = documentService.uploadDocument(project.getId(), file, owner.getId());
        assertThat(v1.getVersionNumber()).isEqualTo(1);

        MockMultipartFile file2 = new MockMultipartFile(
                "file", "v2.txt", "text/plain", "Version 2 content".getBytes());

        DocumentUploadResponse v2 = documentService.uploadDocument(project.getId(), file2, owner.getId());
        assertThat(v2.getVersionNumber()).isEqualTo(1);

        var documents = documentService.getProjectDocuments(project.getId(), owner.getId());
        assertThat(documents).hasSize(2);
    }

    @Test
    void rejectDuplicateDocument() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "dup.txt", "text/plain", "Same content".getBytes());

        documentService.uploadDocument(project.getId(), file, owner.getId());

        MockMultipartFile dup = new MockMultipartFile(
                "file", "dup-copy.txt", "text/plain", "Same content".getBytes());

        assertThatThrownBy(() -> documentService.uploadDocument(project.getId(), dup, owner.getId()))
                .isInstanceOf(com.autoarchai.exception.DuplicateDocumentException.class);
    }

    @Test
    void rejectUnauthorizedProjectAccess() {
        UUID otherUserId = UUID.randomUUID();

        assertThatThrownBy(() -> documentService.uploadDocument(project.getId(),
                new MockMultipartFile("file", "test.txt", "text/plain", "test".getBytes()), otherUserId))
                .isInstanceOf(com.autoarchai.exception.UnauthorizedProjectAccessException.class);
    }

    @Test
    void deleteDocument() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "deleteme.txt", "text/plain", "Delete me".getBytes());

        DocumentUploadResponse response = documentService.uploadDocument(project.getId(), file, owner.getId());

        documentService.deleteDocument(response.getDocumentId(), project.getId(), owner.getId());

        var documents = documentService.getProjectDocuments(project.getId(), owner.getId());
        assertThat(documents).isEmpty();
    }

}
