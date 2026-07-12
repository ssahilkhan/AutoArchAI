package com.autoarchai.aqie.exception;

import com.autoarchai.exception.ModuleException;

public class QualityEvaluationException extends ModuleException {

    public QualityEvaluationException(String message) {
        super("AQIE", message);
    }

    public QualityEvaluationException(String message, Throwable cause) {
        super("AQIE", message, cause);
    }
}
