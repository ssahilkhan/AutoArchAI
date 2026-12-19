package com.autoarchai.avce.exception;

import com.autoarchai.exception.ModuleException;

public class ReportNotFoundException extends ModuleException {

    public ReportNotFoundException(String message) {
        super("AVCE", message);
    }

    public ReportNotFoundException(java.util.UUID projectId) {
        super("AVCE", "Validation report not found for project: " + projectId);
    }
}
