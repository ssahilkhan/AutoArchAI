package com.autoarchai.reasoning.exception;

import java.util.UUID;

public class DocumentNotParsedException extends RuntimeException {

    public DocumentNotParsedException(UUID documentId) {
        super("Document has not been parsed yet: " + documentId
                + ". Call POST /documents/{id}/parse first.");
    }

}
