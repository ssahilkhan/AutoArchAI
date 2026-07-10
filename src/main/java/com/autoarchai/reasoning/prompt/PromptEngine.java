package com.autoarchai.reasoning.prompt;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class PromptEngine {

    private static final String CURRENT_VERSION = "2.0.0";

    private final Map<String, PromptTemplate> templates;

    public PromptEngine() {
        this.templates = new LinkedHashMap<>();
        registerDefaultTemplates();
    }

    private void registerDefaultTemplates() {
        register(createRequirementAnalysisTemplate());
        register(createCrossReferenceTemplate());
        register(createConsistencyTemplate());
        register(createCompletenessTemplate());
    }

    private void register(PromptTemplate template) {
        templates.put(template.id(), template);
    }

    public PromptTemplate getTemplate(String id) {
        PromptTemplate template = templates.get(id);
        if (template == null) {
            throw new IllegalArgumentException("Unknown prompt template: " + id
                    + ". Available: " + templates.keySet());
        }
        return template;
    }

    public List<PromptTemplate> getAllTemplates() {
        return List.copyOf(templates.values());
    }

    public String render(String templateId, Map<String, String> variables) {
        PromptTemplate template = getTemplate(templateId);
        template.validate(variables);
        String rendered = template.renderUserPrompt(variables);
        log.debug("Rendered prompt template '{}' (v{}) with {} variables, {} chars",
                templateId, template.version(), variables.size(), rendered.length());
        return rendered;
    }

    public String getSystemPrompt(String templateId) {
        return getTemplate(templateId).systemPrompt();
    }

    public String getCurrentVersion() {
        return CURRENT_VERSION;
    }

    public PromptVersion getVersionInfo() {
        return PromptVersion.builder()
                .id("hrre-reasoning")
                .version(CURRENT_VERSION)
                .description("Hybrid Requirement Reasoning Engine - Prompt Templates")
                .created(java.time.LocalDateTime.now())
                .build();
    }

    private PromptTemplate createRequirementAnalysisTemplate() {
        return PromptTemplate.builder()
                .id("requirement-analysis")
                .version(CURRENT_VERSION)
                .description("Analyze requirements for missing, ambiguous, conflicting, duplicate, and incomplete items")
                .systemPrompt("""
                        You are a senior requirements engineering analyst. Your task is to analyze software requirements \
                        and identify issues. You must ONLY return a JSON response in the exact format specified. \
                        Do NOT include any explanatory text outside the JSON response.

                        Analyze the requirements for:
                        1. MISSING_REQUIREMENT - Requirements that are missing but should be present
                        2. AMBIGUOUS_REQUIREMENT - Requirements with unclear or subjective terms
                        3. CONFLICTING_REQUIREMENT - Requirements that contradict each other
                        4. DUPLICATE_REQUIREMENT - Requirements that describe the same feature
                        5. INCOMPLETE_REQUIREMENT - Requirements lacking necessary details

                        For each observation provide:
                        - type: the observation type
                        - title: short descriptive title
                        - description: detailed explanation
                        - reason: why this was identified as an issue
                        - evidence: specific evidence from the requirements
                        - supportingRequirementIds: array of related requirement IDs
                        - confidence: 0.0 to 1.0 score
                        - suggestion: recommended action

                        Response format (JSON only):
                        {
                          "observations": [
                            {
                              "type": "MISSING_REQUIREMENT",
                              "title": "...",
                              "description": "...",
                              "reason": "...",
                              "evidence": "...",
                              "supportingRequirementIds": [],
                              "confidence": 0.0,
                              "suggestion": "..."
                            }
                          ]
                        }""")
                .userPromptTemplate("""
                        Analyze the following requirements specification and identify requirement issues.

                        Section Context:
                        {{sectionContext}}

                        Requirements:
                        {{requirements}}

                        Additional Context:
                        {{additionalContext}}""")
                .requiredVariables(Map.of(
                        "requirements", "List of requirements to analyze",
                        "sectionContext", "Section hierarchy context",
                        "additionalContext", "Additional context information"
                ))
                .build();
    }

    private PromptTemplate createCrossReferenceTemplate() {
        return PromptTemplate.builder()
                .id("cross-reference-validation")
                .version(CURRENT_VERSION)
                .description("Validate cross-references between requirements")
                .systemPrompt("""
                        You are a requirements validation specialist. Your task is to validate cross-references \
                        between requirements in a specification. Identify references to requirements that do not exist, \
                        circular dependencies, and inconsistent references.

                        For each issue provide:
                        - type: CROSS_REFERENCE_ISSUE
                        - title: short descriptive title
                        - description: detailed explanation
                        - reason: why this is a cross-reference issue
                        - evidence: specific evidence from the requirements
                        - supportingRequirementIds: array of related requirement IDs
                        - confidence: 0.0 to 1.0 score
                        - suggestion: recommended action

                        Response format (JSON only):
                        {
                          "observations": [
                            {
                              "type": "CROSS_REFERENCE_ISSUE",
                              "title": "...",
                              "description": "...",
                              "reason": "...",
                              "evidence": "...",
                              "supportingRequirementIds": [],
                              "confidence": 0.0,
                              "suggestion": "..."
                            }
                          ]
                        }""")
                .userPromptTemplate("""
                        Validate cross-references in these requirements.

                        Requirements with their relationships:
                        {{requirements}}

                        Relationship Map:
                        {{relationships}}""")
                .requiredVariables(Map.of(
                        "requirements", "List of requirements with their IDs and descriptions",
                        "relationships", "Relationship mapping between requirements"
                ))
                .build();
    }

    private PromptTemplate createConsistencyTemplate() {
        return PromptTemplate.builder()
                .id("consistency-check")
                .version(CURRENT_VERSION)
                .description("Check requirement consistency across the specification")
                .systemPrompt("""
                        You are a requirements consistency analyst. Your task is to check whether requirements \
                        are consistent with each other in terms of terminology, level of detail, and format.

                        For each issue provide:
                        - type: INCONSISTENT_REQUIREMENT
                        - title, description, reason, evidence, supportingRequirementIds, confidence, suggestion

                        Response format (JSON only):
                        {
                          "observations": [
                            {
                              "type": "INCONSISTENT_REQUIREMENT",
                              "title": "...",
                              "description": "...",
                              "reason": "...",
                              "evidence": "...",
                              "supportingRequirementIds": [],
                              "confidence": 0.0,
                              "suggestion": "..."
                            }
                          ]
                        }""")
                .userPromptTemplate("""
                        Check consistency of these requirements.

                        Requirements:
                        {{requirements}}

                        Keyword Usage:
                        {{keywords}}""")
                .requiredVariables(Map.of(
                        "requirements", "List of requirements",
                        "keywords", "Keyword usage across requirements"
                ))
                .build();
    }

    private PromptTemplate createCompletenessTemplate() {
        return PromptTemplate.builder()
                .id("completeness-check")
                .version(CURRENT_VERSION)
                .description("Check requirement completeness and identify gaps")
                .systemPrompt("""
                        You are a requirements completeness analyst. Your task is to identify gaps in the \
                        requirements specification where important aspects are not covered.

                        For each issue provide:
                        - type: COMPLETENESS_GAP
                        - title, description, reason, evidence, supportingRequirementIds, confidence, suggestion

                        Response format (JSON only):
                        {
                          "observations": [
                            {
                              "type": "COMPLETENESS_GAP",
                              "title": "...",
                              "description": "...",
                              "reason": "...",
                              "evidence": "...",
                              "supportingRequirementIds": [],
                              "confidence": 0.0,
                              "suggestion": "..."
                            }
                          ]
                        }""")
                .userPromptTemplate("""
                        Check completeness of this requirements specification.

                        Requirement Types Present:
                        {{requirementTypes}}

                        Requirements by Section:
                        {{requirementsBySection}}

                        Domain Context:
                        {{domainContext}}""")
                .requiredVariables(Map.of(
                        "requirementTypes", "Types of requirements present",
                        "requirementsBySection", "Requirements organized by section",
                        "domainContext", "Domain and project context"
                ))
                .build();
    }

}
