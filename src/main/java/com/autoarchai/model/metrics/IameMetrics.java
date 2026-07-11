package com.autoarchai.model.metrics;

import com.autoarchai.common.metrics.AbstractModuleMetrics;
import org.springframework.stereotype.Component;

@Component
public class IameMetrics extends AbstractModuleMetrics {

    private long modelsBuilt = 0;
    private long validationsPerformed = 0;

    @Override
    public String getModuleName() {
        return "IAME";
    }

    public void recordModelBuild(long elementCount) {
        modelsBuilt++;
    }

    public void recordValidation() {
        validationsPerformed++;
    }

    public long getModelsBuilt() {
        return modelsBuilt;
    }

    public long getValidationsPerformed() {
        return validationsPerformed;
    }
}
