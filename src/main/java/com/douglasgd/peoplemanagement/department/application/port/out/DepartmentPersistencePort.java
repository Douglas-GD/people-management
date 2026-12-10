package com.douglasgd.peoplemanagement.department.application.port.out;

import com.douglasgd.peoplemanagement.department.domain.model.Department;
import com.douglasgd.peoplemanagement.department.domain.valueobject.CostCenterCode;
import com.douglasgd.peoplemanagement.department.domain.valueobject.DepartmentName;

public interface DepartmentPersistencePort {

    boolean isNameAvailable(DepartmentName name);

    boolean isCostCenterCodeAvailable(CostCenterCode costCenterCode);

    void save(Department department);
}
