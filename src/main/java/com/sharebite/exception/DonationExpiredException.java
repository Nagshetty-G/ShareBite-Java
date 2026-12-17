package com.sharebite.exception;

/** Thrown when a receiver attempts to claim an expired donation. */
public class DonationExpiredException extends Exception {
    public DonationExpiredException(String message) {
        super(message);
    }
}
