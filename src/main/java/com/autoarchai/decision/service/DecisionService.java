package com.autoarchai.decision.service;

import com.autoarchai.decision.dto.*;
import com.autoarchai.decision.engine.DecisionEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DecisionService {

    private final DecisionEngine decisionEngine;

    public List<ArchitectureDecisionDto> generateDecisions(UUID projectId, DecisionRequest request) {
        log.info("Generating architecture decisions for project {}", projectId);
        return decisionEngine.generateDecisions(projectId, request);
    }

    public List<ArchitectureDecisionDto> getDecisions(UUID projectId) {
        return decisionEngine.getDecisions(projectId);
    }

    public Optional<ArchitectureDecisionDto> getDecisionById(UUID id) {
        return decisionEngine.getDecisionById(id);
    }

    public List<ArchitectureDecisionDto> getDecisionHistory(String decisionId) {
        return decisionEngine.getDecisionHistory(decisionId);
    }

    public DecisionCompareResult compareDecisions(UUID projectId) {
        return decisionEngine.compareDecisions(projectId);
    }

    public DecisionExplanation explainDecision(String decisionId, UUID projectId) {
        return decisionEngine.explainDecision(decisionId, projectId);
    }
}
