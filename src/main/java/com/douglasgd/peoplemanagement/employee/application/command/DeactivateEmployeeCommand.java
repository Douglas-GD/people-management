package com.douglasgd.peoplemanagement.employee.application.command;

import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;

/** Application input for employee deactivation. */
public record DeactivateEmployeeCommand(EmployeeId employeeId) {
}
