package com.autoarchai.common.metrics;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
public abstract class AbstractModuleMetrics implements ModuleMetrics {

    private final AtomicLong executionTimeMs = new AtomicLong(0);
    private final AtomicLong processingCount = new AtomicLong(0);
    private final AtomicLong failureCount = new AtomicLong(0);
    private final AtomicLong cacheHits = new AtomicLong(0);
    private final AtomicLong cacheMisses = new AtomicLong(0);

    public void recordExecution(long durationMs) {
        executionTimeMs.addAndGet(durationMs);
        processingCount.incrementAndGet();
    }

    public void recordFailure() {
        failureCount.incrementAndGet();
    }

    public void recordCacheHit() {
        cacheHits.incrementAndGet();
    }

    public void recordCacheMiss() {
        cacheMisses.incrementAndGet();
    }

    @Override
    public long getExecutionTimeMs() {
        return executionTimeMs.get();
    }

    @Override
    public long getProcessingCount() {
        return processingCount.get();
    }

    @Override
    public long getFailureCount() {
        return failureCount.get();
    }

    @Override
    public long getCacheHits() {
        return cacheHits.get();
    }

    @Override
    public long getCacheMisses() {
        return cacheMisses.get();
    }

    @Override
    public double getAverageProcessingTimeMs() {
        long count = processingCount.get();
        return count == 0 ? 0.0 : (double) executionTimeMs.get() / count;
    }

    public void logSummary() {
        log.info("[{}] Metrics: executions={}, failures={}, avgTimeMs={}, cacheHits={}, cacheMisses={}",
                getModuleName(), getProcessingCount(), getFailureCount(),
                String.format("%.2f", getAverageProcessingTimeMs()),
                getCacheHits(), getCacheMisses());
    }
}
