package com.autoarchai.mapper;

import com.autoarchai.dto.ProjectRequest;
import com.autoarchai.dto.ProjectResponse;
import com.autoarchai.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "projectStatus", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Project toEntity(ProjectRequest request);

    @Mapping(source = "owner.id", target = "ownerId")
    ProjectResponse toResponse(Project project);

}
