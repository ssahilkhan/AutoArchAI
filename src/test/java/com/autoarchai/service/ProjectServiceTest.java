package com.autoarchai.service;

import com.autoarchai.dto.ProjectRequest;
import com.autoarchai.dto.ProjectResponse;
import com.autoarchai.entity.AccountStatus;
import com.autoarchai.entity.Project;
import com.autoarchai.entity.ProjectStatus;
import com.autoarchai.entity.Role;
import com.autoarchai.entity.User;
import com.autoarchai.exception.ProjectNotFoundException;
import com.autoarchai.exception.UnauthorizedProjectAccessException;
import com.autoarchai.mapper.ProjectMapper;
import com.autoarchai.repository.ProjectRepository;
import com.autoarchai.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProjectMapper projectMapper;

    @InjectMocks private ProjectService projectService;

    private final User owner = User.builder()
            .id(UUID.randomUUID()).firstName("Owner").lastName("Test")
            .email("owner@test.com").password("encoded")
            .role(Role.ROLE_USER).accountStatus(AccountStatus.ACTIVE)
            .build();

    @Test
    void createProject_success() {
        ProjectRequest request = ProjectRequest.builder()
                .projectName("Test Project").projectDescription("Desc").build();

        when(userRepository.findById(owner.getId())).thenReturn(Optional.of(owner));
        when(projectMapper.toEntity(request)).thenReturn(Project.builder()
                .projectName("Test Project").projectDescription("Desc").build());
        when(projectRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(projectMapper.toResponse(any())).thenReturn(ProjectResponse.builder()
                .projectName("Test Project").build());

        ProjectResponse response = projectService.createProject(owner.getId(), request);

        assertThat(response.getProjectName()).isEqualTo("Test Project");
    }

    @Test
    void getUserProjects_returnsList() {
        when(projectRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId()))
                .thenReturn(List.of());
        List<ProjectResponse> projects = projectService.getUserProjects(owner.getId());
        assertThat(projects).isEmpty();
    }

    @Test
    void getProjectById_asOwner_success() {
        UUID projectId = UUID.randomUUID();
        Project project = Project.builder()
                .id(projectId).owner(owner).projectName("My Project")
                .projectStatus(ProjectStatus.DRAFT).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(projectMapper.toResponse(project)).thenReturn(ProjectResponse.builder()
                .projectName("My Project").build());

        ProjectResponse response = projectService.getProjectById(projectId, owner.getId());
        assertThat(response.getProjectName()).isEqualTo("My Project");
    }

    @Test
    void getProjectById_notOwner_throwsException() {
        UUID projectId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        Project project = Project.builder()
                .id(projectId).owner(owner).projectName("My Project").build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.getProjectById(projectId, otherUserId))
                .isInstanceOf(UnauthorizedProjectAccessException.class);
    }

    @Test
    void getProjectById_notFound_throwsException() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getProjectById(projectId, owner.getId()))
                .isInstanceOf(ProjectNotFoundException.class);
    }

    @Test
    void updateProject_notOwner_throwsException() {
        UUID projectId = UUID.randomUUID();
        ProjectRequest request = ProjectRequest.builder().projectName("New Name").build();
        Project project = Project.builder().id(projectId).owner(owner).build();

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.updateProject(projectId, UUID.randomUUID(), request))
                .isInstanceOf(UnauthorizedProjectAccessException.class);
    }

    @Test
    void deleteProject_notFound_throwsException() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.deleteProject(projectId, owner.getId()))
                .isInstanceOf(ProjectNotFoundException.class);
    }

}
