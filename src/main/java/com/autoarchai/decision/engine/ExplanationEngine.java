package com.autoarchai.decision.engine;

import com.autoarchai.decision.dto.DecisionExplanation;
import com.autoarchai.decision.entity.ArchitectureDecision;
import com.autoarchai.decision.knowledge.KnowledgeBase;
import com.autoarchai.decision.knowledge.KnowledgeEntry;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service("esadeExplanationEngine")
public class ExplanationEngine {

    public DecisionExplanation explain(ArchitectureDecision decision, KnowledgeBase knowledgeBase) {
        String why = buildWhyExplanation(decision);
        String evidence = buildEvidence(decision);
        List<String> tradeOffs = buildTradeOffs(decision, knowledgeBase);
        List<String> alternatives = buildAlternatives(decision, knowledgeBase);
        List<String> references = buildReferences(decision, knowledgeBase);

        String aiRec = decision.getSupportingAiObservation();
        boolean aiConsulted = aiRec != null && !aiRec.isBlank();
        boolean agreement = aiConsulted && !hasConflict(decision);

        return DecisionExplanation.builder()
                .decisionId(decision.getDecisionId())
                .why(why)
                .evidence(evidence)
                .tradeOffs(tradeOffs)
                .alternatives(alternatives)
                .confidence(decision.getConfidence())
                .engineeringReferences(references)
                .aiConsulted(aiConsulted)
                .aiRecommendation(aiConsulted ? aiRec : null)
                .ruleAiAgreement(agreement)
                .build();
    }

    private String buildWhyExplanation(ArchitectureDecision decision) {
        StringBuilder sb = new StringBuilder();
        sb.append("Decision '").append(decision.getDecisionName()).append("' was made because:\n");
        if (decision.getSupportingRules() != null && !decision.getSupportingRules().isBlank()) {
            sb.append("- Engineering rule triggered: ").append(decision.getSupportingRules()).append("\n");
        }
        if (decision.getSupportingRequirements() != null && !decision.getSupportingRequirements().isBlank()) {
            sb.append("- Supporting requirements: ").append(decision.getSupportingRequirements()).append("\n");
        }
        sb.append("- Reason: ").append(decision.getReason());
        return sb.toString();
    }

    private String buildEvidence(ArchitectureDecision decision) {
        StringBuilder sb = new StringBuilder();
        sb.append("Evidence supporting this decision:\n");
        sb.append("1. Rule engine evaluation matched with confidence weight: ")
                .append(decision.getConfidence()).append("\n");
        if (decision.getSupportingRules() != null) {
            sb.append("2. Applied rule: ").append(decision.getSupportingRules()).append("\n");
        }
        if (decision.getConflictResolutionNote() != null) {
            sb.append("3. ").append(decision.getConflictResolutionNote());
        }
        return sb.toString();
    }

    private List<String> buildTradeOffs(ArchitectureDecision decision, KnowledgeBase knowledgeBase) {
        List<String> tradeOffs = new ArrayList<>();

        if (decision.getDecisionName() != null) {
            String searchName = decision.getDecisionName().toLowerCase();
            for (KnowledgeEntry entry : knowledgeBase.getAllEntries()) {
                if (entry.name().toLowerCase().contains(searchName)
                        || searchName.contains(entry.name().toLowerCase().replace(" ", ""))) {
                    if (entry.advantages() != null) {
                        tradeOffs.add("Advantage: " + entry.advantages().split(";")[0].trim());
                    }
                    if (entry.disadvantages() != null) {
                        tradeOffs.add("Trade-off: " + entry.disadvantages().split(";")[0].trim());
                    }
                    break;
                }
            }
        }

        tradeOffs.add("Confidence level: " + (decision.getConfidence() * 100) + "%");

        if (decision.getConflictResolutionNote() != null) {
            tradeOffs.add("Note: " + decision.getConflictResolutionNote());
        }

        return tradeOffs;
    }

    private List<String> buildAlternatives(ArchitectureDecision decision, KnowledgeBase knowledgeBase) {
        List<String> alternatives = new ArrayList<>();

        if (decision.getSupportingAiObservation() != null
                && !decision.getSupportingAiObservation().isBlank()
                && hasConflict(decision)) {
            alternatives.add("AI recommended a different approach: " + decision.getSupportingAiObservation());
        }

        if (decision.getDecisionName() != null) {
            String searchName = decision.getDecisionName().toLowerCase();
            for (KnowledgeEntry entry : knowledgeBase.getAllEntries()) {
                String entryName = entry.name().toLowerCase();
                if (!entryName.contains(searchName) && !searchName.contains(entryName.replace(" ", ""))) {
                    if (isRelatedAlternative(entryName, searchName)) {
                        alternatives.add("Alternative pattern: " + entry.name() + " - " + entry.description());
                    }
                }
            }
        }

        return alternatives;
    }

    private List<String> buildReferences(ArchitectureDecision decision, KnowledgeBase knowledgeBase) {
        List<String> references = new ArrayList<>();
        references.add("Decision ID: " + decision.getDecisionId());
        references.add("Version: " + decision.getVersion());
        references.add("Status: " + decision.getStatus());

        if (decision.getSupportingRules() != null) {
            references.add("Engineering Rule: " + decision.getSupportingRules());
        }

        if (decision.getDecisionName() != null) {
            String searchName = decision.getDecisionName().toLowerCase();
            for (KnowledgeEntry entry : knowledgeBase.getAllEntries()) {
                if (entry.name().toLowerCase().contains(searchName)
                        || searchName.contains(entry.name().toLowerCase().replace(" ", ""))) {
                    references.add("Knowledge Base Reference: " + entry.id() + " - " + entry.name());
                    break;
                }
            }
        }

        return references;
    }

    private boolean isRelatedAlternative(String entryName, String decisionName) {
        if (entryName.contains("microservice") && decisionName.contains("monolith")) return true;
        if (entryName.contains("monolith") && decisionName.contains("microservice")) return true;
        if (entryName.contains("layered") && decisionName.contains("hexagonal")) return true;
        if (entryName.contains("hexagonal") && decisionName.contains("layered")) return true;
        if (entryName.contains("event") && decisionName.contains("layered")) return true;
        if (entryName.contains("relational") && decisionName.contains("document")) return true;
        if (entryName.contains("document") && decisionName.contains("relational")) return true;
        if (entryName.contains("local cache") && decisionName.contains("distributed")) return true;
        if (entryName.contains("distributed cache") && decisionName.contains("local")) return true;
        return false;
    }

    private boolean hasConflict(ArchitectureDecision decision) {
        return decision.getConflictResolutionNote() != null
                && decision.getConflictResolutionNote().contains("Conflict");
    }
}
