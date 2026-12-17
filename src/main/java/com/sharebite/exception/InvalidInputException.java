package com.sharebite.exception;

/** Thrown when user-supplied form or model data fails validation. */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
