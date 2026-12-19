package com.autoarchai.model.repository;

import com.autoarchai.model.entity.ArchitectureModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ArchitectureModelRepository extends JpaRepository<ArchitectureModel, UUID> {
    List<ArchitectureModel> findByProjectIdOrderByVersionDesc(UUID projectId);
    Optional<ArchitectureModel> findTopByProjectIdOrderByVersionDesc(UUID projectId);
    Optional<ArchitectureModel> findByProjectIdAndVersion(UUID projectId, Integer version);
    long countByProjectId(UUID projectId);
}
