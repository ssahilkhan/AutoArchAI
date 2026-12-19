package com.autoarchai.repository;

import com.autoarchai.entity.AccountStatus;
import com.autoarchai.entity.Project;
import com.autoarchai.entity.ProjectStatus;
import com.autoarchai.entity.Role;
import com.autoarchai.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class ProjectRepositoryTest {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    private User owner;

    @BeforeEach
    void setUp() {
        owner = userRepository.save(User.builder()
                .firstName("Owner")
                .lastName("Test")
                .email("owner@test.com")
                .password("encoded")
                .role(Role.ROLE_USER)
                .accountStatus(AccountStatus.ACTIVE)
                .emailVerified(false)
                .build());
    }

    @Test
    void createAndFindByOwnerId() {
        Project project = Project.builder()
                .owner(owner)
                .projectName("Test Project")
                .projectDescription("A test project")
                .projectStatus(ProjectStatus.DRAFT)
                .build();
        projectRepository.save(project);

        List<Project> projects = projectRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId());
        assertThat(projects).hasSize(1);
        assertThat(projects.get(0).getProjectName()).isEqualTo("Test Project");
    }

    @Test
    void existsByIdAndOwnerId() {
        Project project = Project.builder()
                .owner(owner)
                .projectName("My Project")
                .projectStatus(ProjectStatus.ACTIVE)
                .build();
        project = projectRepository.save(project);

        assertThat(projectRepository.existsByIdAndOwnerId(project.getId(), owner.getId())).isTrue();
        assertThat(projectRepository.existsByIdAndOwnerId(project.getId(), java.util.UUID.randomUUID())).isFalse();
    }

    @Test
    void findByOwnerIdReturnsEmptyForNoProjects() {
        List<Project> projects = projectRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId());
        assertThat(projects).isEmpty();
    }

}
