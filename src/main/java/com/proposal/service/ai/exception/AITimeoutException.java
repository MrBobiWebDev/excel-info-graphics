package com.proposal.service.ai.exception;

public class AITimeoutException extends AIException {
    public AITimeoutException(String message) {
        super(message);
    }

    public AITimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
