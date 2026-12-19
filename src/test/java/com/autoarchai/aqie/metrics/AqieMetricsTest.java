package com.autoarchai.aqie.metrics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AqieMetricsTest {

    private AqieMetrics metrics;

    @BeforeEach
    void setUp() {
        metrics = new AqieMetrics();
    }

    @Test
    void getModuleName_returnsAQIE() {
        assertThat(metrics.getModuleName()).isEqualTo("AQIE");
    }

    @Test
    void initialState_allZero() {
        assertThat(metrics.getEvaluationsPerformed()).isEqualTo(0);
        assertThat(metrics.getDimensionsEvaluated()).isEqualTo(0);
        assertThat(metrics.getRecommendationsGenerated()).isEqualTo(0);
        assertThat(metrics.getDebtItemsFound()).isEqualTo(0);
        assertThat(metrics.getReportsGenerated()).isEqualTo(0);
    }

    @Test
    void recordEvaluation_incrementsCounters() {
        metrics.recordEvaluation(14, 5, 3);

        assertThat(metrics.getEvaluationsPerformed()).isEqualTo(1);
        assertThat(metrics.getDimensionsEvaluated()).isEqualTo(14);
        assertThat(metrics.getRecommendationsGenerated()).isEqualTo(5);
        assertThat(metrics.getDebtItemsFound()).isEqualTo(3);
    }

    @Test
    void recordEvaluation_multipleCalls_accumulates() {
        metrics.recordEvaluation(14, 5, 3);
        metrics.recordEvaluation(14, 3, 2);

        assertThat(metrics.getEvaluationsPerformed()).isEqualTo(2);
        assertThat(metrics.getDimensionsEvaluated()).isEqualTo(28);
        assertThat(metrics.getRecommendationsGenerated()).isEqualTo(8);
        assertThat(metrics.getDebtItemsFound()).isEqualTo(5);
    }

    @Test
    void recordReportGenerated_incrementsCounter() {
        metrics.recordReportGenerated();

        assertThat(metrics.getReportsGenerated()).isEqualTo(1);
    }

    @Test
    void recordReportGenerated_multipleCalls_accumulates() {
        metrics.recordReportGenerated();
        metrics.recordReportGenerated();
        metrics.recordReportGenerated();

        assertThat(metrics.getReportsGenerated()).isEqualTo(3);
    }

    @Test
    void recordExecution_incrementsProcessingCountAndTime() {
        metrics.recordExecution(100);

        assertThat(metrics.getProcessingCount()).isEqualTo(1);
        assertThat(metrics.getExecutionTimeMs()).isEqualTo(100);
    }

    @Test
    void recordExecution_multipleCalls_accumulates() {
        metrics.recordExecution(100);
        metrics.recordExecution(200);

        assertThat(metrics.getProcessingCount()).isEqualTo(2);
        assertThat(metrics.getExecutionTimeMs()).isEqualTo(300);
        assertThat(metrics.getAverageProcessingTimeMs()).isEqualTo(150.0);
    }

    @Test
    void recordFailure_incrementsCounter() {
        metrics.recordFailure();

        assertThat(metrics.getFailureCount()).isEqualTo(1);
    }

    @Test
    void getAverageProcessingTimeMs_noExecutions_returnsZero() {
        assertThat(metrics.getAverageProcessingTimeMs()).isEqualTo(0.0);
    }

    @Test
    void recordCacheHit_incrementsCounter() {
        metrics.recordCacheHit();

        assertThat(metrics.getCacheHits()).isEqualTo(1);
    }

    @Test
    void recordCacheMiss_incrementsCounter() {
        metrics.recordCacheMiss();

        assertThat(metrics.getCacheMisses()).isEqualTo(1);
    }

    @Test
    void combinedMetrics_allWorkTogether() {
        metrics.recordEvaluation(14, 5, 3);
        metrics.recordEvaluation(14, 2, 1);
        metrics.recordReportGenerated();
        metrics.recordReportGenerated();
        metrics.recordExecution(500);
        metrics.recordExecution(300);
        metrics.recordFailure();

        assertThat(metrics.getEvaluationsPerformed()).isEqualTo(2);
        assertThat(metrics.getDimensionsEvaluated()).isEqualTo(28);
        assertThat(metrics.getRecommendationsGenerated()).isEqualTo(7);
        assertThat(metrics.getDebtItemsFound()).isEqualTo(4);
        assertThat(metrics.getReportsGenerated()).isEqualTo(2);
        assertThat(metrics.getProcessingCount()).isEqualTo(2);
        assertThat(metrics.getExecutionTimeMs()).isEqualTo(800);
        assertThat(metrics.getAverageProcessingTimeMs()).isEqualTo(400.0);
        assertThat(metrics.getFailureCount()).isEqualTo(1);
    }
}
