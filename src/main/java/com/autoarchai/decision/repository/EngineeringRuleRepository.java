package com.autoarchai.decision.repository;

import com.autoarchai.decision.entity.EngineeringRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EngineeringRuleRepository extends JpaRepository<EngineeringRule, UUID> {

    List<EngineeringRule> findByEnabledTrueOrderByPriorityDesc();

    List<EngineeringRule> findByRuleGroupOrderByPriorityDesc(String ruleGroup);

    Optional<EngineeringRule> findByRuleId(String ruleId);
}
