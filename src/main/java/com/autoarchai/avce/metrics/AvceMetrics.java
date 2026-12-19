package com.autoarchai.avce.metrics;

import com.autoarchai.common.metrics.AbstractModuleMetrics;
import org.springframework.stereotype.Component;

@Component
public class AvceMetrics extends AbstractModuleMetrics {

    private long validationsPerformed = 0;
    private long findingsGenerated = 0;
    private long smellsDetected = 0;
    private long risksIdentified = 0;
    private long reportsGenerated = 0;

    @Override
    public String getModuleName() {
        return "AVCE";
    }

    public void recordValidation(long findingCount) {
        validationsPerformed++;
        findingsGenerated += findingCount;
    }

    public void recordSmellDetected() {
        smellsDetected++;
    }

    public void recordRiskIdentified() {
        risksIdentified++;
    }

    public void recordReportGenerated() {
        reportsGenerated++;
    }

    public long getValidationsPerformed() {
        return validationsPerformed;
    }

    public long getFindingsGenerated() {
        return findingsGenerated;
    }

    public long getSmellsDetected() {
        return smellsDetected;
    }

    public long getRisksIdentified() {
        return risksIdentified;
    }

    public long getReportsGenerated() {
        return reportsGenerated;
    }
}
