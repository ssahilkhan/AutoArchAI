package com.autoarchai.itre.repository;

import com.autoarchai.itre.entity.RecommendationExplanation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecommendationExplanationRepository extends JpaRepository<RecommendationExplanation, UUID> {

    Optional<RecommendationExplanation> findByRecommendationId(UUID recommendationId);
}
