package com.douglasgd.peoplemanagement.department.infrastructure.persistence;

import com.douglasgd.peoplemanagement.employee.application.port.out.DepartmentLookupPort;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import org.springframework.stereotype.Repository;

@Repository
public class DepartmentLookupAdapter implements DepartmentLookupPort {

    private final DepartmentJpaRepository repository;

    public DepartmentLookupAdapter(DepartmentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existsById(DepartmentId departmentId) {
        return repository.existsById(departmentId.value());
    }
}
