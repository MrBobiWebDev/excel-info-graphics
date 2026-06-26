package com.proposal.service.ai.exception;

public class AIMalformedResponseException extends AIException {
    public AIMalformedResponseException(String message) {
        super(message);
    }

    public AIMalformedResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
