package com.douglasgd.peoplemanagement.employee.domain.valueobject;

/** A non-blank employee name. */
public record EmployeeName(String value) {

    private static final int MAX_LENGTH = 150;

    public EmployeeName {
        value = normalize(value);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Employee name must not be empty.");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Employee name must not exceed 150 characters.");
        }
    }

    private static String normalize(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Employee name must be provided.");
        }
        return value.strip();
    }
}
