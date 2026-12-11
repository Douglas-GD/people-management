package com.douglasgd.peoplemanagement.department.infrastructure.persistence;

import com.douglasgd.peoplemanagement.department.domain.model.Department;
import com.douglasgd.peoplemanagement.department.domain.valueobject.CostCenterCode;
import com.douglasgd.peoplemanagement.department.domain.valueobject.DepartmentName;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "departments")
public class DepartmentJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "cost_center_code", nullable = false, length = 50)
    private String costCenterCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected DepartmentJpaEntity() {
    }

    private DepartmentJpaEntity(Department department) {
        id = department.id().value();
        name = department.name().value();
        costCenterCode = department.costCenterCode().value();
        createdAt = department.createdAt();
        updatedAt = department.updatedAt();
    }

    public static DepartmentJpaEntity from(Department department) {
        return new DepartmentJpaEntity(department);
    }

    public Department toDomain() {
        return Department.reconstitute(
                new DepartmentId(id), new DepartmentName(name), new CostCenterCode(costCenterCode), createdAt, updatedAt);
    }

    public UUID id() { return id; }
    public String name() { return name; }
    public String costCenterCode() { return costCenterCode; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
    public long version() { return version; }
}
