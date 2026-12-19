package com.autoarchai.model.repository;

import com.autoarchai.model.entity.ArchitectureRelationship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ArchitectureRelationshipRepository extends JpaRepository<ArchitectureRelationship, UUID> {
    List<ArchitectureRelationship> findByModelId(UUID modelId);
    List<ArchitectureRelationship> findBySourceElementId(UUID sourceElementId);
    List<ArchitectureRelationship> findByTargetElementId(UUID targetElementId);
    List<ArchitectureRelationship> findByModelIdAndRelationshipType(UUID modelId, String relationshipType);
    long countByModelId(UUID modelId);

    @Query("SELECT r FROM ArchitectureRelationship r WHERE r.sourceElementId = :elementId OR r.targetElementId = :elementId")
    List<ArchitectureRelationship> findByElementId(@Param("elementId") UUID elementId);

    @Query("SELECT r FROM ArchitectureRelationship r WHERE r.modelId = :modelId AND (r.sourceElementId = :sourceId AND r.targetElementId = :targetId)")
    List<ArchitectureRelationship> findBySourceAndTarget(@Param("modelId") UUID modelId, @Param("sourceId") UUID sourceId, @Param("targetId") UUID targetId);
}
