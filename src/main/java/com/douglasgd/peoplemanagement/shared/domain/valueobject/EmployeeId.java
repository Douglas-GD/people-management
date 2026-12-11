package com.douglasgd.peoplemanagement.shared.domain.valueobject;

import java.util.UUID;

/** Identifies an employee aggregate. */
public record EmployeeId(UUID value) {

    public EmployeeId {
        if (value == null) {
            throw new IllegalArgumentException("Employee id must be provided.");
        }
    }
}
