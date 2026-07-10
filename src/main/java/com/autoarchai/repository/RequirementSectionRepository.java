package com.autoarchai.repository;

import com.autoarchai.entity.RequirementSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RequirementSectionRepository extends JpaRepository<RequirementSection, UUID> {

    List<RequirementSection> findByDocumentIdOrderBySectionLevelAscSectionNumberAsc(UUID documentId);

    @Modifying
    @Query("DELETE FROM RequirementSection r WHERE r.document.id = :documentId")
    void deleteByDocumentId(@Param("documentId") UUID documentId);
}
