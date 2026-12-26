package com.personalfinance.exceptions;

/** Thrown when a requested business resource does not exist. */
public class ResourceNotFoundException extends RuntimeException {

    /** Creates an exception with a clear, client-safe message. */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
