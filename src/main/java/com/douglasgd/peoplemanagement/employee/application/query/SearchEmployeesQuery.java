package com.douglasgd.peoplemanagement.employee.application.query;

import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;

/** Application input for employee search; non-null filters are combined with AND. */
public record SearchEmployeesQuery(
        String departmentName,
        DepartmentId departmentId,
        PositionId positionId,
        EmployeeStatus status,
        String email,
        String name,
        PageRequest pageRequest) {

    public SearchEmployeesQuery {
        if (pageRequest == null) {
            pageRequest = PageRequest.defaults();
        }
    }
}
