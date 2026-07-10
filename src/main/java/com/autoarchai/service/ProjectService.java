package com.autoarchai.service;

import com.autoarchai.dto.ProjectRequest;
import com.autoarchai.dto.ProjectResponse;
import com.autoarchai.entity.Project;
import com.autoarchai.entity.User;
import com.autoarchai.exception.ProjectNotFoundException;
import com.autoarchai.exception.UnauthorizedProjectAccessException;
import com.autoarchai.exception.UserNotFoundException;
import com.autoarchai.mapper.ProjectMapper;
import com.autoarchai.repository.ProjectRepository;
import com.autoarchai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;

    @Transactional
    public ProjectResponse createProject(UUID ownerId, ProjectRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> UserNotFoundException.byId(ownerId));

        Project project = projectMapper.toEntity(request);
        project.setOwner(owner);
        project = projectRepository.save(project);

        return projectMapper.toResponse(project);
    }

    public List<ProjectResponse> getUserProjects(UUID ownerId) {
        return projectRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId)
                .stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    public ProjectResponse getProjectById(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException(projectId, userId);
        }

        return projectMapper.toResponse(project);
    }

    @Transactional
    public ProjectResponse updateProject(UUID projectId, UUID userId, ProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException(projectId, userId);
        }

        project.setProjectName(request.getProjectName());
        if (request.getProjectDescription() != null) {
            project.setProjectDescription(request.getProjectDescription());
        }

        project = projectRepository.save(project);
        return projectMapper.toResponse(project);
    }

    @Transactional
    public void deleteProject(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        if (!project.getOwner().getId().equals(userId)) {
            throw new UnauthorizedProjectAccessException(projectId, userId);
        }

        projectRepository.delete(project);
    }

}
