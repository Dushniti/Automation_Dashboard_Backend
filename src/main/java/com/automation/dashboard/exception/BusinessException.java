package com.automation.dashboard.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown for business rule violations such as attempting to start an
 * already-running execution or stopping an already-completed one.
 * Maps to HTTP 409 Conflict by default.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class BusinessException extends RuntimeException {

    private final int statusCode;

    public BusinessException(String message) {
        super(message);
        this.statusCode = HttpStatus.CONFLICT.value();
    }

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.statusCode = status.value();
    }

    public int getStatusCode() {
        return statusCode;
    }
}
