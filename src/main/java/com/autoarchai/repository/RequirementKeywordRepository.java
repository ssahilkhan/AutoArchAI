package com.autoarchai.repository;

import com.autoarchai.entity.RequirementKeyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RequirementKeywordRepository extends JpaRepository<RequirementKeyword, UUID> {

    List<RequirementKeyword> findByRequirementId(UUID requirementId);

    @Query("SELECT k FROM RequirementKeyword k WHERE k.requirement.document.id = :documentId ORDER BY k.weight DESC")
    List<RequirementKeyword> findByDocumentId(@Param("documentId") UUID documentId);

    @Modifying
    @Query("DELETE FROM RequirementKeyword k WHERE k.requirement.document.id = :documentId")
    void deleteByDocumentId(@Param("documentId") UUID documentId);
}
