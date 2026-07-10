package com.autoarchai.repository;

import com.autoarchai.entity.Document;
import com.autoarchai.entity.Project;
import com.autoarchai.entity.Requirement;
import com.autoarchai.entity.RequirementStatus;
import com.autoarchai.entity.RequirementType;
import com.autoarchai.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class RequirementRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private RequirementRepository requirementRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;
    private Project project;
    private Document document;

    @BeforeEach
    void setUp() {
        user = userRepository.save(User.builder()
                .firstName("Test")
                .lastName("User")
                .email("test" + System.nanoTime() + "@test.com")
                .password("password")
                .role(com.autoarchai.entity.Role.ROLE_USER)
                .accountStatus(com.autoarchai.entity.AccountStatus.ACTIVE)
                .build());
        em.flush();

        project = projectRepository.save(Project.builder()
                .projectName("Test Project")
                .projectDescription("Description")
                .owner(user)
                .projectStatus(com.autoarchai.entity.ProjectStatus.ACTIVE)
                .build());
        em.flush();

        document = em.persistAndFlush(Document.builder()
                .project(project)
                .originalFilename("test.txt")
                .storedFilename("test-uuid.txt")
                .fileExtension("txt")
                .mimeType("text/plain")
                .fileSize(100L)
                .uploadStatus(com.autoarchai.entity.UploadStatus.STORED)
                .currentVersion(1)
                .checksumSha256("abc123")
                .build());
        em.flush();
    }

    @Test
    void saveAndFindRequirement() {
        Requirement req = Requirement.builder()
                .document(document)
                .requirementType(RequirementType.FUNCTIONAL)
                .requirementIdentifier("FR-001")
                .title("Test requirement")
                .description("The system shall do X.")
                .confidenceScore(85.0)
                .pageNumber(1)
                .lineNumber(10)
                .status(RequirementStatus.PARSED)
                .build();

        Requirement saved = requirementRepository.save(req);
        em.flush();
        em.clear();

        Requirement found = requirementRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getRequirementIdentifier()).isEqualTo("FR-001");
        assertThat(found.getRequirementType()).isEqualTo(RequirementType.FUNCTIONAL);
        assertThat(found.getTitle()).isEqualTo("Test requirement");
    }

    @Test
    void findRequirementsByProjectId() {
        Requirement req1 = requirementRepository.save(Requirement.builder()
                .document(document)
                .requirementType(RequirementType.FUNCTIONAL)
                .requirementIdentifier("FR-001")
                .title("FR 1")
                .confidenceScore(80.0)
                .pageNumber(1)
                .lineNumber(10)
                .status(RequirementStatus.PARSED)
                .build());

        Requirement req2 = requirementRepository.save(Requirement.builder()
                .document(document)
                .requirementType(RequirementType.NON_FUNCTIONAL)
                .requirementIdentifier("NFR-001")
                .title("NFR 1")
                .confidenceScore(75.0)
                .pageNumber(1)
                .lineNumber(20)
                .status(RequirementStatus.PARSED)
                .build());

        em.flush();

        List<Requirement> requirements = requirementRepository.findByProjectId(project.getId());
        assertThat(requirements).hasSize(2);
    }

    @Test
    void findRequirementsByDocumentId() {
        Requirement req = requirementRepository.save(Requirement.builder()
                .document(document)
                .requirementType(RequirementType.FUNCTIONAL)
                .requirementIdentifier("FR-001")
                .title("FR 1")
                .confidenceScore(80.0)
                .pageNumber(1)
                .lineNumber(10)
                .status(RequirementStatus.PARSED)
                .build());
        em.flush();

        List<Requirement> requirements = requirementRepository
                .findByDocumentIdOrderByPageNumberAscLineNumberAsc(document.getId());
        assertThat(requirements).hasSize(1);
        assertThat(requirements.getFirst().getId()).isEqualTo(req.getId());
    }

    @Test
    void deleteRequirementsByDocumentId() {
        requirementRepository.save(Requirement.builder()
                .document(document)
                .requirementType(RequirementType.FUNCTIONAL)
                .requirementIdentifier("FR-001")
                .title("FR 1")
                .confidenceScore(80.0)
                .pageNumber(1)
                .lineNumber(10)
                .status(RequirementStatus.PARSED)
                .build());
        em.flush();

        requirementRepository.deleteByDocumentId(document.getId());
        em.flush();

        List<Requirement> remaining = requirementRepository
                .findByDocumentIdOrderByPageNumberAscLineNumberAsc(document.getId());
        assertThat(remaining).isEmpty();
    }
}
