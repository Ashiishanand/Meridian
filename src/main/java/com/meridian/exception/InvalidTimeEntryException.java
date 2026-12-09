package com.meridian.exception;

/** Thrown when a time entry is invalid. The message is shown to the user. */
public class InvalidTimeEntryException extends Exception {
    public InvalidTimeEntryException(String message) {
        super(message);
    }
}
