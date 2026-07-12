package com.autoarchai.aqie.exception;

import com.autoarchai.exception.ModuleException;

public class QualityReportNotFoundException extends ModuleException {

    public QualityReportNotFoundException(String message) {
        super("AQIE", message);
    }
}
