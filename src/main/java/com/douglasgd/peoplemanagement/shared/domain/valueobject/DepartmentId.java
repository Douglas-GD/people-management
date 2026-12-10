package com.douglasgd.peoplemanagement.shared.domain.valueobject;

import java.util.UUID;

/** Identifies a department aggregate. */
public record DepartmentId(UUID value) {

    public DepartmentId {
        if (value == null) {
            throw new IllegalArgumentException("Department id must be provided.");
        }
    }
}
