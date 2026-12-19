package com.autoarchai.avce.exception;

import com.autoarchai.exception.ModuleException;

public class ValidationEngineException extends ModuleException {

    public ValidationEngineException(String module, String message) {
        super(module, message);
    }

    public ValidationEngineException(String module, String message, Throwable cause) {
        super(module, message, cause);
    }
}
