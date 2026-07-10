package com.autoarchai.exception;

import java.util.UUID;

public class UnauthorizedProjectAccessException extends RuntimeException {

    public UnauthorizedProjectAccessException(UUID projectId, UUID userId) {
        super("User " + userId + " is not authorized to access project " + projectId);
    }

}
