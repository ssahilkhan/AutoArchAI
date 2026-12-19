package com.autoarchai.exception;

public class DuplicateDocumentException extends RuntimeException {

    public DuplicateDocumentException(String checksum, String filename) {
        super("Duplicate document detected: " + filename + " with checksum " + checksum);
    }

}
