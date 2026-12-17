package com.sharebite.exception;

/** Thrown when login credentials are invalid or account is not approved. */
public class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}
