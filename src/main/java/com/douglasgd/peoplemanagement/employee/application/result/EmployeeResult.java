package com.douglasgd.peoplemanagement.employee.application.result;

import com.douglasgd.peoplemanagement.employee.domain.model.Employee;
import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.time.Instant;

/** Application representation of an employee. */
public record EmployeeResult(
        EmployeeId id,
        String name,
        String email,
        DepartmentId departmentId,
        PositionId positionId,
        EmployeeStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public static EmployeeResult from(Employee employee) {
        return new EmployeeResult(
                employee.id(), employee.name().value(), employee.email().value(), employee.departmentId(),
                employee.positionId(), employee.status(), employee.createdAt(), employee.updatedAt());
    }
}
