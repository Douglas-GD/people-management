package com.douglasgd.peoplemanagement.shared.application.exception;

/** Signals a valid command references a resource that does not exist. */
public final class InvalidReferenceException extends RuntimeException {

    public InvalidReferenceException(String message) {
        super(message);
    }
}
