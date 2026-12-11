package com.douglasgd.peoplemanagement.department.domain.service;

/** Validates externally established uniqueness facts for a department. */
public final class DepartmentUniquenessPolicy {

    public void validate(boolean nameAvailable, boolean costCenterCodeAvailable) {
        if (!nameAvailable) {
            throw new IllegalStateException("Department name is already in use.");
        }
        if (!costCenterCodeAvailable) {
            throw new IllegalStateException("Cost center code is already in use.");
        }
    }
}
