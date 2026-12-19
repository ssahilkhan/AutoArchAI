package com.autoarchai.itre.metrics;

import com.autoarchai.common.metrics.AbstractModuleMetrics;
import org.springframework.stereotype.Component;

@Component
public class ItreMetrics extends AbstractModuleMetrics {

    private long recommendationsGenerated = 0;
    private long rulesTriggered = 0;
    private long compatibilityIssuesFound = 0;

    @Override
    public String getModuleName() {
        return "ITRE";
    }

    public void recordRecommendation(long count) {
        recommendationsGenerated += count;
    }

    public void recordRulesTriggered(long count) {
        rulesTriggered += count;
    }

    public void recordCompatibilityIssues(long count) {
        compatibilityIssuesFound += count;
    }

    public long getRecommendationsGenerated() {
        return recommendationsGenerated;
    }

    public long getRulesTriggered() {
        return rulesTriggered;
    }

    public long getCompatibilityIssuesFound() {
        return compatibilityIssuesFound;
    }
}
