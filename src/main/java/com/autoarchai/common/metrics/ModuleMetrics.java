package com.autoarchai.common.metrics;

import java.util.Map;

public interface ModuleMetrics {

    String getModuleName();

    long getExecutionTimeMs();

    long getProcessingCount();

    long getFailureCount();

    long getCacheHits();

    long getCacheMisses();

    double getAverageProcessingTimeMs();

    default Map<String, Object> toMap() {
        return Map.of(
                "module", getModuleName(),
                "executionTimeMs", getExecutionTimeMs(),
                "processingCount", getProcessingCount(),
                "failureCount", getFailureCount(),
                "cacheHits", getCacheHits(),
                "cacheMisses", getCacheMisses(),
                "avgProcessingTimeMs", getAverageProcessingTimeMs()
        );
    }
}
