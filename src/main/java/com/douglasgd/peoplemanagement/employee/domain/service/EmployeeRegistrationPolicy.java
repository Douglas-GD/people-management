package com.douglasgd.peoplemanagement.employee.domain.service;

/** Validates externally established facts required to register an employee. */
public final class EmployeeRegistrationPolicy {

    public void validate(boolean emailAvailable, boolean departmentExists, boolean positionExists) {
        if (!emailAvailable) {
            throw new IllegalStateException("Employee email is already in use.");
        }
        if (!departmentExists) {
            throw new IllegalStateException("Employee department does not exist.");
        }
        if (!positionExists) {
            throw new IllegalStateException("Employee position does not exist.");
        }
    }
}
