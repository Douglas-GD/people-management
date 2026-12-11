package com.douglasgd.peoplemanagement.department.domain.valueobject;

/** A non-blank department name. */
public record DepartmentName(String value) {

    private static final int MAX_LENGTH = 100;

    public DepartmentName {
        value = normalize(value);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Department name must not be empty.");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Department name must not exceed 100 characters.");
        }
    }

    private static String normalize(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Department name must be provided.");
        }
        return value.strip();
    }
}
