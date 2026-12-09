package com.meridian.exception;

/** Thrown when someone registers with an email that is already in use. */
public class DuplicateEmailException extends Exception {
    public DuplicateEmailException(String email) {
        super("An account with email '" + email + "' already exists.");
    }
}
