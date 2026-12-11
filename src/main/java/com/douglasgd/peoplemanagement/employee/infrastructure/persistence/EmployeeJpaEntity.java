package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import com.douglasgd.peoplemanagement.employee.domain.model.Employee;
import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.employee.domain.valueobject.EmailAddress;
import com.douglasgd.peoplemanagement.employee.domain.valueobject.EmployeeName;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "employees")
public class EmployeeJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "position_id", nullable = false)
    private UUID positionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmployeeStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected EmployeeJpaEntity() {
    }

    private EmployeeJpaEntity(Employee employee) {
        apply(employee);
    }

    public static EmployeeJpaEntity from(Employee employee) {
        return new EmployeeJpaEntity(employee);
    }

    public void updateFrom(Employee employee) {
        apply(employee);
    }

    public Employee toDomain() {
        return Employee.reconstitute(
                new EmployeeId(id), new EmployeeName(name), new EmailAddress(email), new DepartmentId(departmentId),
                new PositionId(positionId), status, createdAt, updatedAt);
    }

    public long version() {
        return version;
    }

    public UUID id() { return id; }
    public String name() { return name; }
    public String email() { return email; }
    public UUID departmentId() { return departmentId; }
    public UUID positionId() { return positionId; }
    public EmployeeStatus status() { return status; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }

    private void apply(Employee employee) {
        id = employee.id().value();
        name = employee.name().value();
        email = employee.email().value();
        departmentId = employee.departmentId().value();
        positionId = employee.positionId().value();
        status = employee.status();
        createdAt = employee.createdAt();
        updatedAt = employee.updatedAt();
    }
}
