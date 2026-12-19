package com.autoarchai.exception;

public class ProcessingException extends ModuleException {

    public ProcessingException(String module, String message) {
        super(module, message);
    }

    public ProcessingException(String module, String message, Throwable cause) {
        super(module, message, cause);
    }
}
