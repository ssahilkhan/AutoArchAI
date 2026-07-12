package com.autoarchai.aqie.metrics;

import com.autoarchai.common.metrics.AbstractModuleMetrics;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class AqieMetrics extends AbstractModuleMetrics {

    private final AtomicLong evaluationsPerformed = new AtomicLong(0);
    private final AtomicLong dimensionsEvaluated = new AtomicLong(0);
    private final AtomicLong recommendationsGenerated = new AtomicLong(0);
    private final AtomicLong debtItemsFound = new AtomicLong(0);
    private final AtomicLong reportsGenerated = new AtomicLong(0);

    @Override
    public String getModuleName() {
        return "AQIE";
    }

    public void recordEvaluation(int dimensionCount, int recommendationCount, int debtItemCount) {
        evaluationsPerformed.incrementAndGet();
        dimensionsEvaluated.addAndGet(dimensionCount);
        recommendationsGenerated.addAndGet(recommendationCount);
        debtItemsFound.addAndGet(debtItemCount);
    }

    public void recordReportGenerated() {
        reportsGenerated.incrementAndGet();
    }

    public long getEvaluationsPerformed() {
        return evaluationsPerformed.get();
    }

    public long getDimensionsEvaluated() {
        return dimensionsEvaluated.get();
    }

    public long getRecommendationsGenerated() {
        return recommendationsGenerated.get();
    }

    public long getDebtItemsFound() {
        return debtItemsFound.get();
    }

    public long getReportsGenerated() {
        return reportsGenerated.get();
    }
}
