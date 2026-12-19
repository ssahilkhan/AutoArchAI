package com.autoarchai.repository;

import com.autoarchai.entity.Requirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RequirementRepository extends JpaRepository<Requirement, UUID> {

    List<Requirement> findByDocumentIdOrderByPageNumberAscLineNumberAsc(UUID documentId);

    List<Requirement> findByDocumentId(UUID documentId);

    @Query("SELECT r FROM Requirement r WHERE r.document.project.id = :projectId ORDER BY r.pageNumber, r.lineNumber")
    List<Requirement> findByProjectId(@Param("projectId") UUID projectId);

    List<Requirement> findBySectionId(UUID sectionId);

    List<Requirement> findByDocumentIdAndRequirementType(UUID documentId, String requirementType);

    @Query("SELECT r FROM Requirement r WHERE r.id = :id AND r.document.project.id = :projectId")
    Optional<Requirement> findByIdAndProjectId(@Param("id") UUID id, @Param("projectId") UUID projectId);

    @Query("SELECT r FROM Requirement r WHERE r.document.id = :documentId")
    List<Requirement> findIdsByDocumentId(@Param("documentId") UUID documentId);

    @Modifying
    @Query("DELETE FROM Requirement r WHERE r.document.id = :documentId")
    void deleteByDocumentId(@Param("documentId") UUID documentId);

    long countByDocumentId(UUID documentId);
}
