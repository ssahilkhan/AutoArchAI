package com.autoarchai.itre.repository;

import com.autoarchai.itre.entity.RecommendationAlternative;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RecommendationAlternativeRepository extends JpaRepository<RecommendationAlternative, UUID> {

    List<RecommendationAlternative> findByRecommendationIdOrderByRankAsc(UUID recommendationId);

    void deleteByRecommendationId(UUID recommendationId);
}
