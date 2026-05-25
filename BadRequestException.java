package com.finance.manager.exception;

/**
 * Thrown when a request contains invalid or malformed data.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
