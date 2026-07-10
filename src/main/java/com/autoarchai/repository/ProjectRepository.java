package com.autoarchai.repository;

import com.autoarchai.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    List<Project> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);

}
