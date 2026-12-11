package com.douglasgd.peoplemanagement.employee.application.port.out;

import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;

public interface DepartmentLookupPort {

    boolean existsById(DepartmentId departmentId);
}
