package com.proposal.service.ai.exception;

public class AIRateLimitException extends AIException {
    public AIRateLimitException(String message) {
        super(message);
    }

    public AIRateLimitException(String message, Throwable cause) {
        super(message, cause);
    }
}
