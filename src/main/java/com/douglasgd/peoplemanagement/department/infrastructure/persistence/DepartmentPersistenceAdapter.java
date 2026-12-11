package com.douglasgd.peoplemanagement.department.infrastructure.persistence;

import com.douglasgd.peoplemanagement.audit.infrastructure.AuditOutboxWriter;
import com.douglasgd.peoplemanagement.department.application.port.out.DepartmentPersistencePort;
import com.douglasgd.peoplemanagement.department.domain.model.Department;
import com.douglasgd.peoplemanagement.department.domain.valueobject.CostCenterCode;
import com.douglasgd.peoplemanagement.department.domain.valueobject.DepartmentName;
import com.douglasgd.peoplemanagement.shared.infrastructure.persistence.PersistenceExceptionMapper;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class DepartmentPersistenceAdapter implements DepartmentPersistencePort {

    private final DepartmentJpaRepository repository;
    private final AuditOutboxWriter auditOutboxWriter;

    public DepartmentPersistenceAdapter(DepartmentJpaRepository repository, AuditOutboxWriter auditOutboxWriter) {
        this.repository = repository;
        this.auditOutboxWriter = auditOutboxWriter;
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
            DepartmentJpaEntity persisted = repository.saveAndFlush(DepartmentJpaEntity.from(department));
            auditOutboxWriter.record("Department", persisted.id(), persisted.version(), "INSERT", persisted.updatedAt(),
                    UUID.randomUUID(), Map.of("id", persisted.id(), "name", persisted.name(),
                            "costCenterCode", persisted.costCenterCode(), "createdAt", persisted.createdAt(),
                            "updatedAt", persisted.updatedAt(), "version", persisted.version()));
        } catch (RuntimeException exception) {
            throw PersistenceExceptionMapper.map(exception);
        }
    }
}
