package com.sharebite.exception;

/** Thrown when a donation has already been claimed by another receiver. */
public class DonationAlreadyClaimedException extends Exception {
    public DonationAlreadyClaimedException(String message) {
        super(message);
    }
}
