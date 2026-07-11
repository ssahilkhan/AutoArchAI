package com.autoarchai.exception;

public class ConfigurationException extends ModuleException {

    public ConfigurationException(String module, String message) {
        super(module, message);
    }

    public ConfigurationException(String module, String message, Throwable cause) {
        super(module, message, cause);
    }
}
