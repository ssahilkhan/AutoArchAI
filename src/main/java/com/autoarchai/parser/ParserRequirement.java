package com.autoarchai.parser;

import com.autoarchai.entity.RequirementType;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ParserRequirement {
    private final UUID id;
    private final UUID sectionId;
    private String requirementIdentifier;
    private final String title;
    private final String fullText;
    private final int pageNumber;
    private final int lineNumber;
    private final RequirementType requirementType;
    private final Double confidenceScore;
    private final Map<String, List<String>> keywordMatches;

    public ParserRequirement(UUID id, UUID sectionId, String requirementIdentifier,
                             String title, String fullText, int pageNumber, int lineNumber,
                             RequirementType requirementType, Double confidenceScore,
                             Map<String, List<String>> keywordMatches) {
        this.id = id;
        this.sectionId = sectionId;
        this.requirementIdentifier = requirementIdentifier;
        this.title = title;
        this.fullText = fullText;
        this.pageNumber = pageNumber;
        this.lineNumber = lineNumber;
        this.requirementType = requirementType;
        this.confidenceScore = confidenceScore;
        this.keywordMatches = keywordMatches;
    }

    public UUID id() { return id; }
    public UUID sectionId() { return sectionId; }
    public String requirementIdentifier() { return requirementIdentifier; }
    public void setRequirementIdentifier(String id) { this.requirementIdentifier = id; }
    public String title() { return title; }
    public String fullText() { return fullText; }
    public int pageNumber() { return pageNumber; }
    public int lineNumber() { return lineNumber; }
    public RequirementType requirementType() { return requirementType; }
    public Double confidenceScore() { return confidenceScore; }
    public Map<String, List<String>> keywordMatches() { return keywordMatches; }
}
