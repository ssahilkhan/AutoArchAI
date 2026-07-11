package com.autoarchai.decision.engine;

import com.autoarchai.decision.dto.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DecisionEngine {

    List<ArchitectureDecisionDto> generateDecisions(UUID projectId, DecisionRequest request);

    List<ArchitectureDecisionDto> getDecisions(UUID projectId);

    Optional<ArchitectureDecisionDto> getDecisionById(UUID id);

    List<ArchitectureDecisionDto> getDecisionHistory(String decisionId);

    DecisionCompareResult compareDecisions(UUID projectId);

    DecisionExplanation explainDecision(String decisionId, UUID projectId);
}
