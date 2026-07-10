package com.autoarchai.repository;

import com.autoarchai.entity.AccountStatus;
import com.autoarchai.entity.Document;
import com.autoarchai.entity.Project;
import com.autoarchai.entity.ProjectStatus;
import com.autoarchai.entity.Role;
import com.autoarchai.entity.UploadStatus;
import com.autoarchai.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class DocumentRepositoryTest {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    private Project project;

    @BeforeEach
    void setUp() {
        User owner = userRepository.save(User.builder()
                .firstName("Owner")
                .lastName("Test")
                .email("doc-owner@test.com")
                .password("encoded")
                .role(Role.ROLE_USER)
                .accountStatus(AccountStatus.ACTIVE)
                .emailVerified(false)
                .build());

        project = projectRepository.save(Project.builder()
                .owner(owner)
                .projectName("Doc Test Project")
                .projectStatus(ProjectStatus.DRAFT)
                .build());
    }

    @Test
    void saveAndFindByProjectId() {
        Document doc = Document.builder()
                .project(project)
                .originalFilename("test.pdf")
                .storedFilename("stored-test.pdf")
                .fileExtension("pdf")
                .mimeType("application/pdf")
                .fileSize(1024L)
                .uploadStatus(UploadStatus.STORED)
                .currentVersion(1)
                .checksumSha256("abc123")
                .build();
        documentRepository.save(doc);

        List<Document> docs = documentRepository.findByProjectIdOrderByCreatedAtDesc(project.getId());
        assertThat(docs).hasSize(1);
        assertThat(docs.get(0).getOriginalFilename()).isEqualTo("test.pdf");
    }

    @Test
    void findByIdAndProjectId() {
        Document doc = Document.builder()
                .project(project)
                .originalFilename("report.docx")
                .storedFilename("stored-report.docx")
                .fileExtension("docx")
                .mimeType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                .fileSize(2048L)
                .uploadStatus(UploadStatus.UPLOADED)
                .currentVersion(1)
                .checksumSha256("def456")
                .build();
        doc = documentRepository.save(doc);

        var found = documentRepository.findByIdAndProjectId(doc.getId(), project.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getOriginalFilename()).isEqualTo("report.docx");

        var notFound = documentRepository.findByIdAndProjectId(doc.getId(), UUID.randomUUID());
        assertThat(notFound).isEmpty();
    }

    @Test
    void existsByProjectIdAndChecksumSha256() {
        Document doc = Document.builder()
                .project(project)
                .originalFilename("unique.pdf")
                .storedFilename("stored-unique.pdf")
                .fileExtension("pdf")
                .mimeType("application/pdf")
                .fileSize(512L)
                .uploadStatus(UploadStatus.STORED)
                .currentVersion(1)
                .checksumSha256("unique123")
                .build();
        documentRepository.save(doc);

        assertThat(documentRepository.existsByProjectIdAndChecksumSha256(project.getId(), "unique123")).isTrue();
        assertThat(documentRepository.existsByProjectIdAndChecksumSha256(project.getId(), "nonexistent")).isFalse();
    }

    @Test
    void findByProjectIdReturnsEmptyForNoDocuments() {
        List<Document> docs = documentRepository.findByProjectIdOrderByCreatedAtDesc(project.getId());
        assertThat(docs).isEmpty();
    }

}
