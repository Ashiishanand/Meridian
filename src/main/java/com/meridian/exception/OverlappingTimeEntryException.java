package com.meridian.exception;

/**
 * Thrown when a new time entry overlaps one the user already logged,
 * so the same minutes are never counted twice.
 */
public class OverlappingTimeEntryException extends InvalidTimeEntryException {
    public OverlappingTimeEntryException() {
        super("This time range overlaps with another entry you already logged.");
    }
}
