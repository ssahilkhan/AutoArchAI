package com.autoarchai.itre.repository;

import com.autoarchai.itre.entity.TechnologyRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TechnologyRecommendationRepository extends JpaRepository<TechnologyRecommendation, UUID> {

    List<TechnologyRecommendation> findByProjectIdOrderByCreatedAtDesc(UUID projectId);

    List<TechnologyRecommendation> findByProjectIdAndCategoryOrderByCreatedAtDesc(UUID projectId, String category);

    List<TechnologyRecommendation> findByProjectIdAndStatusOrderByCreatedAtDesc(UUID projectId, String status);

    List<TechnologyRecommendation> findByProjectIdAndVersionOrderByCreatedAtDesc(UUID projectId, Integer version);

    @Query("SELECT t FROM TechnologyRecommendation t WHERE t.projectId = :projectId AND LOWER(t.technologyName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<TechnologyRecommendation> findByTechnologyNameContainingIgnoreCase(@Param("projectId") UUID projectId, @Param("name") String name);

    long countByProjectId(UUID projectId);

    long countByProjectIdAndCategory(UUID projectId, String category);

    @Query("SELECT AVG(t.confidence) FROM TechnologyRecommendation t WHERE t.projectId = :projectId")
    Double averageConfidenceByProjectId(@Param("projectId") UUID projectId);

    List<TechnologyRecommendation> findByProjectIdAndSupersededByIsNullOrderByCategory(UUID projectId);
}
