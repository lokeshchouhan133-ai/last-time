package com.finance.manager.exception;

/**
 * Thrown when a resource conflict occurs (e.g. duplicate category name).
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
