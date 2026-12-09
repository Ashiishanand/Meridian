package com.meridian.exception;

/** Thrown when a unique value such as a goal type name already exists. */
public class DuplicateEntryException extends Exception {
    public DuplicateEntryException(String message) {
        super(message);
    }
}
