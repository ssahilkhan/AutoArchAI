package com.autoarchai.exception;

public class ValidationException extends ModuleException {

    private final String code;

    public ValidationException(String module, String message) {
        super(module, message);
        this.code = "VALIDATION_ERROR";
    }

    public ValidationException(String module, String code, String message) {
        super(module, message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
