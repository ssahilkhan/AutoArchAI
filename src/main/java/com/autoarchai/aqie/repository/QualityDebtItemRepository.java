package com.autoarchai.aqie.repository;

import com.autoarchai.aqie.entity.QualityDebtItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QualityDebtItemRepository extends JpaRepository<QualityDebtItem, UUID> {

    List<QualityDebtItem> findByEvaluationIdOrderByCreatedAtDesc(UUID evaluationId);
}
