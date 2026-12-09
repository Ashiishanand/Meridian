package com.meridian.exception;

/**
 * Unchecked wrapper for SQLException thrown by the DAO layer.
 * Servlets catch it and show a friendly "database error" message instead of a stack trace.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
