package com.douglasgd.peoplemanagement.department.infrastructure.persistence;

import com.douglasgd.peoplemanagement.department.application.port.out.DepartmentPersistencePort;
import com.douglasgd.peoplemanagement.department.domain.model.Department;
import com.douglasgd.peoplemanagement.department.domain.valueobject.CostCenterCode;
import com.douglasgd.peoplemanagement.department.domain.valueobject.DepartmentName;
import com.douglasgd.peoplemanagement.shared.infrastructure.persistence.PersistenceExceptionMapper;
import org.springframework.stereotype.Repository;

@Repository
public class DepartmentPersistenceAdapter implements DepartmentPersistencePort {

    private final DepartmentJpaRepository repository;

    public DepartmentPersistenceAdapter(DepartmentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean isNameAvailable(DepartmentName name) {
        return !repository.existsByNameIgnoreCase(name.value());
    }

    @Override
    public boolean isCostCenterCodeAvailable(CostCenterCode costCenterCode) {
        return !repository.existsByCostCenterCode(costCenterCode.value());
    }

    @Override
    public void save(Department department) {
        try {
            repository.saveAndFlush(DepartmentJpaEntity.from(department));
        } catch (RuntimeException exception) {
            throw PersistenceExceptionMapper.map(exception);
        }
    }
}
