package com.autoarchai.decision.engine;

import com.autoarchai.decision.dto.RuleDefinition;
import com.autoarchai.decision.dto.RuleEvaluationResult;
import com.autoarchai.decision.entity.EngineeringRule;
import com.autoarchai.decision.repository.EngineeringRuleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service("esadeDecisionRuleEngine")
@Slf4j
public class RuleEngine {

    private final EngineeringRuleRepository ruleRepository;
    private final Resource rulesFile;
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
    private final List<RuleDefinition> loadedRules = new ArrayList<>();

    public RuleEngine(EngineeringRuleRepository ruleRepository,
                      @Value("${app.rules.file:classpath:rules/engineering-rules.yml}") Resource rulesFile) {
        this.ruleRepository = ruleRepository;
        this.rulesFile = rulesFile;
    }

    @PostConstruct
    void init() {
        loadRulesFromFile();
        log.info("RuleEngine initialized with {} rules from file", loadedRules.size());
    }

    void loadRulesFromFile() {
        try {
            if (rulesFile.exists()) {
                try (InputStream is = rulesFile.getInputStream()) {
                    RuleDefinition.RuleFile file = yamlMapper.readValue(is, RuleDefinition.RuleFile.class);
                    loadedRules.clear();
                    if (file != null && file.getRules() != null) {
                        loadedRules.addAll(file.getRules());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Could not load rules from file: {}", e.getMessage());
        }
    }

    @Cacheable(value = "ruleEvaluations", key = "#context.hashCode()")
    public RuleEvaluationResult.EvaluationSummary evaluate(Map<String, Object> context) {
        List<RuleEvaluationResult> matched = new ArrayList<>();
        List<RuleEvaluationResult> unmatched = new ArrayList<>();

        List<RuleDefinition> allRules = getAllActiveRules();
        allRules.sort(Comparator.comparingInt(RuleDefinition::getPriority).reversed());

        for (RuleDefinition rule : allRules) {
            boolean matchedRule = evaluateCondition(rule.getCondition(), context);
            String matchedOn = matchedRule ? extractMatchedField(rule.getCondition(), context) : null;
            var result = RuleEvaluationResult.builder()
                    .ruleId(rule.getRuleId())
                    .ruleGroup(rule.getRuleGroup())
                    .priority(rule.getPriority())
                    .recommendation(rule.getRecommendation())
                    .rationale(rule.getRationale())
                    .matched(matchedRule)
                    .matchedOn(matchedOn)
                    .build();
            if (matchedRule) {
                matched.add(result);
            } else {
                unmatched.add(result);
            }
        }

        return new RuleEvaluationResult.EvaluationSummary(
                Collections.unmodifiableList(matched),
                Collections.unmodifiableList(unmatched),
                allRules.size(),
                matched.size());
    }

    @CacheEvict(value = "ruleEvaluations", allEntries = true)
    public void refreshRules() {
        loadRulesFromFile();
        log.info("Rule evaluations cache evicted, rules reloaded");
    }

    List<RuleDefinition> getAllActiveRules() {
        List<RuleDefinition> rules = new ArrayList<>(loadedRules);
        List<EngineeringRule> dbRules = ruleRepository.findByEnabledTrueOrderByPriorityDesc();
        for (EngineeringRule dbRule : dbRules) {
            rules.add(new RuleDefinition(dbRule.getRuleId(), dbRule.getRuleGroup(),
                    dbRule.getPriority(), dbRule.getConditionExpression(),
                    dbRule.getRecommendation(), dbRule.getRationale(), true));
        }
        return rules;
    }

    boolean evaluateCondition(String condition, Map<String, Object> context) {
        if (condition == null || condition.isBlank()) {
            return false;
        }
        String normalizedCondition = condition.trim();

        if (normalizedCondition.contains("||") || normalizedCondition.contains("&&")) {
            return evaluateLogicalExpression(normalizedCondition, context);
        }

        return evaluateSimpleCondition(normalizedCondition, context);
    }

    private boolean evaluateLogicalExpression(String expression, Map<String, Object> context) {
        String[] orParts = expression.split("\\|\\|");
        for (String orPart : orParts) {
            String[] andParts = orPart.split("&&");
            boolean allAndTrue = true;
            for (String andPart : andParts) {
                if (!evaluateSimpleCondition(andPart.trim(), context)) {
                    allAndTrue = false;
                    break;
                }
            }
            if (allAndTrue) {
                return true;
            }
        }
        return false;
    }

    boolean evaluateSimpleCondition(String condition, Map<String, Object> context) {
        condition = condition.trim();

        if (condition.contains("==")) {
            return evaluateEquality(condition, context);
        }
        if (condition.contains(">=")) {
            return evaluateComparison(condition, context, ">=");
        }
        if (condition.contains("<=")) {
            return evaluateComparison(condition, context, "<=");
        }
        if (condition.contains(">")) {
            return evaluateComparison(condition, context, ">");
        }
        if (condition.contains("<")) {
            return evaluateComparison(condition, context, "<");
        }
        if (condition.contains("!=")) {
            return evaluateNotEqual(condition, context);
        }

        return evaluateBooleanField(condition, context);
    }

    private boolean evaluateEquality(String condition, Map<String, Object> context) {
        String[] parts = splitCondition(condition, "==");
        if (parts.length < 2) return false;
        Object value = resolveValue(parts[0].trim(), context);
        String expected = unquote(parts[1].trim());
        return value != null && value.toString().equals(expected);
    }

    private boolean evaluateNotEqual(String condition, Map<String, Object> context) {
        String[] parts = splitCondition(condition, "!=");
        if (parts.length < 2) return false;
        Object value = resolveValue(parts[0].trim(), context);
        String expected = unquote(parts[1].trim());
        return value != null && !value.toString().equals(expected);
    }

    private boolean evaluateComparison(String condition, Map<String, Object> context, String operator) {
        String[] parts = splitCondition(condition, operator);
        if (parts.length < 2) return false;
        Object value = resolveValue(parts[0].trim(), context);
        Number expected = parseNumber(unquote(parts[1].trim()));
        if (value == null || expected == null) return false;
        double actual = ((Number) value).doubleValue();
        double exp = expected.doubleValue();
        return switch (operator) {
            case ">" -> actual > exp;
            case "<" -> actual < exp;
            case ">=" -> actual >= exp;
            case "<=" -> actual <= exp;
            default -> false;
        };
    }

    private boolean evaluateBooleanField(String condition, Map<String, Object> context) {
        if (condition.endsWith(" == true")) {
            String field = condition.substring(0, condition.length() - " == true".length()).trim();
            Object value = resolveValue(field, context);
            return value instanceof Boolean && (Boolean) value;
        }
        if (condition.endsWith(" == false")) {
            String field = condition.substring(0, condition.length() - " == false".length()).trim();
            Object value = resolveValue(field, context);
            return value instanceof Boolean && !(Boolean) value;
        }
        Object value = resolveValue(condition, context);
        return value instanceof Boolean && (Boolean) value;
    }

    Object resolveValue(String field, Map<String, Object> context) {
        String[] parts = field.split("\\.");
        Object current = context;
        for (String part : parts) {
            if (current instanceof Map<?, ?> map) {
                current = map.get(part);
            } else {
                current = null;
                break;
            }
        }
        if (current != null) return current;
        return context.get(field);
    }

    private String extractMatchedField(String condition, Map<String, Object> context) {
        String[] parts = condition.split("\\|\\|");
        for (String part : parts) {
            String trimmed = part.trim();
            if (evaluateSimpleCondition(trimmed, context)) {
                if (trimmed.contains("==")) {
                    return trimmed.split("==")[0].trim();
                }
                return trimmed;
            }
        }
        return condition;
    }

    private String[] splitCondition(String condition, String operator) {
        int idx = condition.indexOf(operator);
        if (idx < 0) return new String[]{condition};
        String left = condition.substring(0, idx).trim();
        String right = condition.substring(idx + operator.length()).trim();
        return new String[]{left, right};
    }

    private String unquote(String s) {
        if (s.startsWith("'") && s.endsWith("'")) return s.substring(1, s.length() - 1);
        if (s.startsWith("\"") && s.endsWith("\"")) return s.substring(1, s.length() - 1);
        return s;
    }

    private Number parseNumber(String s) {
        try {
            if (s.contains(".")) return Double.parseDouble(s);
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
