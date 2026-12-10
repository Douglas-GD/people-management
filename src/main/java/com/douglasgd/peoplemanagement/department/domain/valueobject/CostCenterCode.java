package com.douglasgd.peoplemanagement.department.domain.valueobject;

/** A non-blank cost center code. */
public record CostCenterCode(String value) {

    private static final int MAX_LENGTH = 50;

    public CostCenterCode {
        value = normalize(value);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Cost center code must not be empty.");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Cost center code must not exceed 50 characters.");
        }
    }

    private static String normalize(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Cost center code must be provided.");
        }
        return value.strip();
    }
}
