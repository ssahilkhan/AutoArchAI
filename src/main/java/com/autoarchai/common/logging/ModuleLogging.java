package com.autoarchai.common.logging;

import org.slf4j.MDC;

import java.util.UUID;

public final class ModuleLogging {

    public static final String MODULE_KEY = "module";
    public static final String OPERATION_KEY = "operation";
    public static final String CORRELATION_KEY = "correlationId";
    public static final String VERSION_KEY = "version";
    public static final String EXECUTION_TIME_KEY = "executionTimeMs";

    private ModuleLogging() {}

    public static String generateCorrelationId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    public static void setModuleContext(String module, String operation) {
        MDC.put(MODULE_KEY, module);
        MDC.put(OPERATION_KEY, operation);
        MDC.put(CORRELATION_KEY, generateCorrelationId());
    }

    public static void setModuleContext(String module, String operation, String correlationId) {
        MDC.put(MODULE_KEY, module);
        MDC.put(OPERATION_KEY, operation);
        MDC.put(CORRELATION_KEY, correlationId);
    }

    public static void setVersion(String version) {
        MDC.put(VERSION_KEY, version);
    }

    public static void setExecutionTime(long ms) {
        MDC.put(EXECUTION_TIME_KEY, String.valueOf(ms));
    }

    public static void clearContext() {
        MDC.remove(MODULE_KEY);
        MDC.remove(OPERATION_KEY);
        MDC.remove(CORRELATION_KEY);
        MDC.remove(VERSION_KEY);
        MDC.remove(EXECUTION_TIME_KEY);
    }
}
