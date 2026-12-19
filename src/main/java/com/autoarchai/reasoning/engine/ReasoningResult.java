package com.autoarchai.reasoning.engine;

import com.autoarchai.reasoning.entity.ReasoningObservation;
import com.autoarchai.reasoning.entity.ReasoningSession;
import lombok.Builder;

import java.util.List;

@Builder
public record ReasoningResult(
        ReasoningSession session,
        List<ReasoningObservation> observations,
        long processingTimeMs,
        String aiProvider,
        String promptVersion,
        int tokenUsage,
        boolean validated
) {}
