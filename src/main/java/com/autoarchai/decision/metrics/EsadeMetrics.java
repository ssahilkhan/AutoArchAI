package com.autoarchai.decision.metrics;

import com.autoarchai.common.metrics.AbstractModuleMetrics;
import org.springframework.stereotype.Component;

@Component
public class EsadeMetrics extends AbstractModuleMetrics {

    private long decisionsGenerated = 0;
    private long conflictsResolved = 0;

    @Override
    public String getModuleName() {
        return "ESADE";
    }

    public void recordDecision(long count) {
        decisionsGenerated += count;
    }

    public void recordConflictResolved() {
        conflictsResolved++;
    }

    public long getDecisionsGenerated() {
        return decisionsGenerated;
    }

    public long getConflictsResolved() {
        return conflictsResolved;
    }
}
