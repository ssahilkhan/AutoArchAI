package com.autoarchai.reasoning.metrics;

import com.autoarchai.common.metrics.AbstractModuleMetrics;
import org.springframework.stereotype.Component;

@Component
public class HrreMetrics extends AbstractModuleMetrics {

    private long observationsGenerated = 0;
    private long aiProviderCalls = 0;

    @Override
    public String getModuleName() {
        return "HRRE";
    }

    public void recordObservation(long count) {
        observationsGenerated += count;
    }

    public void recordAiProviderCall() {
        aiProviderCalls++;
    }

    public long getObservationsGenerated() {
        return observationsGenerated;
    }

    public long getAiProviderCalls() {
        return aiProviderCalls;
    }
}
