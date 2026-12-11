package com.douglasgd.peoplemanagement.department.application.result;

import com.douglasgd.peoplemanagement.department.domain.model.Department;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import java.time.Instant;

/** Application representation of a department. */
public record DepartmentResult(DepartmentId id, String name, String costCenterCode, Instant createdAt, Instant updatedAt) {

    public static DepartmentResult from(Department department) {
        return new DepartmentResult(
                department.id(), department.name().value(), department.costCenterCode().value(),
                department.createdAt(), department.updatedAt());
    }
}
