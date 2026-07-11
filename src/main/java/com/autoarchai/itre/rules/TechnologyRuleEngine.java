package com.autoarchai.itre.rules;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service("itreTechnologyRuleEngine")
@Slf4j
public class TechnologyRuleEngine {

    private final ObjectMapper yamlObjectMapper;
    private final String rulesFilePath;
    private final List<TechnologyRuleDefinition> rules = new CopyOnWriteArrayList<>();

    public TechnologyRuleEngine(ObjectMapper yamlObjectMapper,
                                @Value("${app.technology-rules.file:classpath:rules/technology-rules.yml}") String rulesFilePath) {
        this.yamlObjectMapper = yamlObjectMapper;
        this.rulesFilePath = rulesFilePath;
    }

    @PostConstruct
    public void init() {
        loadRulesFromClasspath();
        log.info("TechnologyRuleEngine initialized with {} rules", rules.size());
    }

    private void loadRulesFromClasspath() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("rules/technology-rules.yml")) {
            if (is == null) {
                log.warn("technology-rules.yml not found on classpath");
                return;
            }
            Map<String, Object> root = yamlObjectMapper.readValue(is, new TypeReference<>() {});
            List<Map<String, Object>> ruleList = (List<Map<String, Object>>) root.get("rules");
            if (ruleList != null) {
                for (Map<String, Object> ruleMap : ruleList) {
                    TechnologyRuleDefinition rule = TechnologyRuleDefinition.builder()
                            .ruleId((String) ruleMap.get("ruleId"))
                            .ruleGroup((String) ruleMap.get("ruleGroup"))
                            .priority((Integer) ruleMap.get("priority"))
                            .condition((String) ruleMap.get("condition"))
                            .recommendation((String) ruleMap.get("recommendation"))
                            .alternatives(ruleMap.get("alternatives") != null ? (List<String>) ruleMap.get("alternatives") : List.of())
                            .rationale((String) ruleMap.get("rationale"))
                            .enabled((Boolean) ruleMap.getOrDefault("enabled", true))
                            .build();
                    rules.add(rule);
                }
            }
        } catch (Exception e) {
            log.error("Failed to load technology rules from classpath", e);
        }
    }

    @Cacheable(value = "technologyRuleEvaluations", key = "#context.hashCode()")
    public TechnologyRuleEvaluationResult.EvaluationSummary evaluate(Map<String, Object> context) {
        List<TechnologyRuleEvaluationResult> matched = new ArrayList<>();
        List<TechnologyRuleEvaluationResult> unmatched = new ArrayList<>();

        for (TechnologyRuleDefinition rule : rules) {
            if (!Boolean.TRUE.equals(rule.enabled())) continue;

            boolean result = evaluateCondition(rule.condition(), context);
            TechnologyRuleEvaluationResult evaluationResult = TechnologyRuleDefinitionToResult(rule, result);

            if (result) {
                matched.add(evaluationResult);
            } else {
                unmatched.add(evaluationResult);
            }
        }

        matched.sort(Comparator.comparing(TechnologyRuleEvaluationResult::priority).reversed());

        return TechnologyRuleEvaluationResult.EvaluationSummary.builder()
                .matchedRules(matched)
                .unmatchedRules(unmatched)
                .totalRulesEvaluated(matched.size() + unmatched.size())
                .matchedCount(matched.size())
                .build();
    }

    @CacheEvict(value = "technologyRuleEvaluations", allEntries = true)
    public void refreshRules() {
        rules.clear();
        loadRulesFromClasspath();
        log.info("Technology rules refreshed, {} rules loaded", rules.size());
    }

    public List<TechnologyRuleDefinition> getAllRules() {
        return List.copyOf(rules);
    }

    public int getRuleCount() { return rules.size(); }

    private boolean evaluateCondition(String condition, Map<String, Object> context) {
        if (condition == null || condition.isBlank()) return false;
        String[] orParts = condition.split("\\|\\|");
        for (String orPart : orParts) {
            String[] andParts = orPart.trim().split("&&");
            boolean andResult = true;
            for (String andPart : andParts) {
                andResult = andResult && evaluateSingleCondition(andPart.trim(), context);
            }
            if (andResult) return true;
        }
        return false;
    }

    private boolean evaluateSingleCondition(String condition, Map<String, Object> context) {
        condition = condition.trim();
        if (condition.contains(">=")) {
            String[] parts = condition.split(">=");
            return resolveDouble(parts[0].trim(), context) >= resolveDouble(parts[1].trim(), context);
        } else if (condition.contains("<=")) {
            String[] parts = condition.split("<=");
            return resolveDouble(parts[0].trim(), context) <= resolveDouble(parts[1].trim(), context);
        } else if (condition.contains("==")) {
            String[] parts = condition.split("==");
            String left = resolveString(parts[0].trim(), context);
            String right = parts[1].trim().replace("\"", "").replace("'", "");
            return left.equalsIgnoreCase(right);
        } else if (condition.contains("!=")) {
            String[] parts = condition.split("!=");
            String left = resolveString(parts[0].trim(), context);
            String right = parts[1].trim().replace("\"", "").replace("'", "");
            return !left.equalsIgnoreCase(right);
        } else if (condition.contains(">")) {
            String[] parts = condition.split(">");
            return resolveDouble(parts[0].trim(), context) > resolveDouble(parts[1].trim(), context);
        } else if (condition.contains("<")) {
            String[] parts = condition.split("<");
            return resolveDouble(parts[0].trim(), context) < resolveDouble(parts[1].trim(), context);
        } else {
            Object val = resolveValue(condition, context);
            if (val instanceof Boolean b) return b;
            if (val != null) return Boolean.parseBoolean(val.toString());
            return false;
        }
    }

    private Object resolveValue(String field, Map<String, Object> context) {
        String[] parts = field.split("\\.");
        Object current = context;
        for (String part : parts) {
            if (current instanceof Map<?, ?> map) {
                current = map.get(part);
            } else {
                return null;
            }
        }
        return current;
    }

    private double resolveDouble(String field, Map<String, Object> context) {
        Object val = resolveValue(field.trim(), context);
        if (val instanceof Number n) return n.doubleValue();
        if (val != null) {
            try { return Double.parseDouble(val.toString()); } catch (NumberFormatException e) { return 0; }
        }
        return 0;
    }

    private String resolveString(String field, Map<String, Object> context) {
        Object val = resolveValue(field.trim(), context);
        return val != null ? val.toString() : "";
    }

    private TechnologyRuleEvaluationResult TechnologyRuleDefinitionToResult(TechnologyRuleDefinition rule, boolean matched) {
        return TechnologyRuleEvaluationResult.builder()
                .ruleId(rule.ruleId())
                .ruleGroup(rule.ruleGroup())
                .priority(rule.priority())
                .recommendation(rule.recommendation())
                .alternatives(rule.alternatives())
                .rationale(rule.rationale())
                .matched(matched)
                .matchedOn(matched ? rule.condition() : null)
                .build();
    }
}
