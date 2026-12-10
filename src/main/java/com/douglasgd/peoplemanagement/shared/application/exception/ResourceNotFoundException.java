package com.douglasgd.peoplemanagement.shared.application.exception;

/** Signals a directly requested resource was not found. */
public final class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
