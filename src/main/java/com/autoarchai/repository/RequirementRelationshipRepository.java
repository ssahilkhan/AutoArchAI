package com.autoarchai.repository;

import com.autoarchai.entity.RequirementRelationship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RequirementRelationshipRepository extends JpaRepository<RequirementRelationship, UUID> {

    @Query("SELECT r FROM RequirementRelationship r WHERE r.sourceRequirement.document.id = :documentId")
    List<RequirementRelationship> findByDocumentId(@Param("documentId") UUID documentId);

    @Modifying
    @Query("DELETE FROM RequirementRelationship r WHERE r.sourceRequirement.document.id = :documentId")
    void deleteByDocumentId(@Param("documentId") UUID documentId);

    List<RequirementRelationship> findBySourceRequirementId(UUID sourceRequirementId);

    List<RequirementRelationship> findByTargetRequirementId(UUID targetRequirementId);
}
