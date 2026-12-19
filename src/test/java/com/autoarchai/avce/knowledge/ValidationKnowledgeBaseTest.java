package com.autoarchai.avce.knowledge;

import com.autoarchai.avce.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidationKnowledgeBaseTest {

    private ValidationKnowledgeBase knowledgeBase;

    @BeforeEach
    void setUp() {
        knowledgeBase = new ValidationKnowledgeBase();
        knowledgeBase.init();
    }

    @Test
    void shouldLoadDefaultValidationRules() {
        assertTrue(knowledgeBase.getValidationRuleCount() > 0);
    }

    @Test
    void shouldLoadDefaultSmellRules() {
        assertTrue(knowledgeBase.getSmellRuleCount() > 0);
    }

    @Test
    void shouldLoadDefaultComplianceRules() {
        assertTrue(knowledgeBase.getComplianceRuleCount() > 0);
    }

    @Test
    void shouldLoadDefaultCompatibilityRules() {
        assertTrue(knowledgeBase.getCompatibilityRuleCount() > 0);
    }

    @Test
    void shouldLoadDefaultRiskRules() {
        assertTrue(knowledgeBase.getRiskRuleCount() > 0);
    }

    @Test
    void shouldRetrieveRulesByCategory() {
        List<ValidationRule> rules = knowledgeBase.getValidationRulesByCategory(ValidationCategory.CLEAN_ARCHITECTURE);
        assertFalse(rules.isEmpty());
        rules.forEach(r -> assertEquals(ValidationCategory.CLEAN_ARCHITECTURE, r.getCategory()));
    }

    @Test
    void shouldRetrieveRulesByPrinciple() {
        List<ComplianceRule> rules = knowledgeBase.getComplianceRulesByPrinciple(CompliancePrinciple.SINGLE_RESPONSIBILITY);
        assertFalse(rules.isEmpty());
        rules.forEach(r -> assertEquals(CompliancePrinciple.SINGLE_RESPONSIBILITY, r.getPrinciple()));
    }

    @Test
    void shouldRetrieveSmellRulesByType() {
        List<SmellRule> rules = knowledgeBase.getSmellRulesByType(SmellType.GOD_COMPONENT);
        assertFalse(rules.isEmpty());
        rules.forEach(r -> assertEquals(SmellType.GOD_COMPONENT, r.getSmellType()));
    }

    @Test
    void shouldRetrieveRiskRulesByCategory() {
        List<RiskRule> rules = knowledgeBase.getRiskRulesByCategory(RiskCategory.SECURITY);
        assertFalse(rules.isEmpty());
        rules.forEach(r -> assertEquals(RiskCategory.SECURITY, r.getCategory()));
    }

    @Test
    void shouldHaveUniqueValidationRuleIds() {
        List<ValidationRule> rules = knowledgeBase.getValidationRules();
        List<String> ids = rules.stream().map(ValidationRule::getRuleId).toList();
        assertEquals(ids.size(), ids.stream().distinct().count());
    }

    @Test
    void shouldHaveUniqueComplianceRuleIds() {
        List<ComplianceRule> rules = knowledgeBase.getComplianceRules();
        List<String> ids = rules.stream().map(ComplianceRule::getRuleId).toList();
        assertEquals(ids.size(), ids.stream().distinct().count());
    }
}
