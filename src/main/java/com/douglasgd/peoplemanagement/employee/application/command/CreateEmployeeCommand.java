package com.douglasgd.peoplemanagement.employee.application.command;

import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;

/** Application input for employee creation. */
public record CreateEmployeeCommand(String name, String email, DepartmentId departmentId, PositionId positionId) {
}
