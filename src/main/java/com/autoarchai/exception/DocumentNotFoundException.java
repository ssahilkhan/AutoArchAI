package com.autoarchai.exception;

import java.util.UUID;

public class DocumentNotFoundException extends RuntimeException {

    public DocumentNotFoundException(UUID id) {
        super("Document not found with id: " + id);
    }

    public DocumentNotFoundException(UUID documentId, UUID projectId) {
        super("Document not found with id: " + documentId + " in project: " + projectId);
    }

}
