package com.douglasgd.peoplemanagement.position.domain.valueobject;

/** A non-blank position title. */
public record PositionTitle(String value) {

    private static final int MAX_LENGTH = 100;

    public PositionTitle {
        value = normalize(value);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Position title must not be empty.");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Position title must not exceed 100 characters.");
        }
    }

    private static String normalize(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Position title must be provided.");
        }
        return value.strip();
    }
}
