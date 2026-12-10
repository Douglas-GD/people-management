package com.douglasgd.peoplemanagement.shared.application.exception;

/** Signals a command conflicts with a business uniqueness rule. */
public final class BusinessConflictException extends RuntimeException {

    public BusinessConflictException(String message) {
        super(message);
    }
}
