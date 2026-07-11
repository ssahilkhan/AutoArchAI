package com.autoarchai.exception;

public abstract class ModuleException extends RuntimeException {

    private final String module;

    protected ModuleException(String module, String message) {
        super(message);
        this.module = module;
    }

    protected ModuleException(String module, String message, Throwable cause) {
        super(message, cause);
        this.module = module;
    }

    public String getModule() {
        return module;
    }
}
