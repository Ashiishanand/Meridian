package com.meridian.exception;

/** Thrown when goal form input fails validation. The message is shown to the user. */
public class InvalidGoalException extends Exception {
    public InvalidGoalException(String message) {
        super(message);
    }
}
