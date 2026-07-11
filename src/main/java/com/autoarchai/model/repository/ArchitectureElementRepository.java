package com.autoarchai.model.repository;

import com.autoarchai.model.entity.ArchitectureElement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ArchitectureElementRepository extends JpaRepository<ArchitectureElement, UUID> {
    List<ArchitectureElement> findByModelId(UUID modelId);
    List<ArchitectureElement> findByModelIdAndElementType(UUID modelId, String elementType);
    long countByModelId(UUID modelId);

    @Query("SELECT e FROM ArchitectureElement e WHERE e.modelId = :modelId AND LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<ArchitectureElement> findByNameContainingIgnoreCase(@Param("modelId") UUID modelId, @Param("name") String name);

    @Query("SELECT DISTINCT e.elementType FROM ArchitectureElement e WHERE e.modelId = :modelId")
    List<String> findDistinctElementTypes(@Param("modelId") UUID modelId);

    @Query("SELECT e FROM ArchitectureElement e WHERE e.modelId = :modelId AND e.sourceDecisionId = :decisionId")
    List<ArchitectureElement> findByModelIdAndSourceDecisionId(@Param("modelId") UUID modelId, @Param("decisionId") String decisionId);
}
