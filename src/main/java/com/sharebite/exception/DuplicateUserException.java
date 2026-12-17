package com.sharebite.exception;

/** Thrown when attempting to register with an email that already exists. */
public class DuplicateUserException extends Exception {
    public DuplicateUserException(String message) {
        super(message);
    }
}
