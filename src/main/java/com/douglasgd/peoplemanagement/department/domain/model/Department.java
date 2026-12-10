package com.douglasgd.peoplemanagement.department.domain.model;

import com.douglasgd.peoplemanagement.department.domain.valueobject.CostCenterCode;
import com.douglasgd.peoplemanagement.department.domain.valueobject.DepartmentName;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import java.time.Instant;

/** The department aggregate. */
public final class Department {

    private final DepartmentId id;
    private final DepartmentName name;
    private final CostCenterCode costCenterCode;
    private final Instant createdAt;
    private final Instant updatedAt;

    private Department(
            DepartmentId id,
            DepartmentName name,
            CostCenterCode costCenterCode,
            Instant createdAt,
            Instant updatedAt) {
        this.id = required(id, "Department id must be provided.");
        this.name = required(name, "Department name must be provided.");
        this.costCenterCode = required(costCenterCode, "Cost center code must be provided.");
        this.createdAt = required(createdAt, "Department creation time must be provided.");
        this.updatedAt = required(updatedAt, "Department update time must be provided.");
        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Department update time must not precede creation time.");
        }
    }

    public static Department create(
            DepartmentId id, DepartmentName name, CostCenterCode costCenterCode, Instant occurredAt) {
        return new Department(id, name, costCenterCode, occurredAt, occurredAt);
    }

    public static Department reconstitute(
            DepartmentId id,
            DepartmentName name,
            CostCenterCode costCenterCode,
            Instant createdAt,
            Instant updatedAt) {
        return new Department(id, name, costCenterCode, createdAt, updatedAt);
    }

    public DepartmentId id() {
        return id;
    }

    public DepartmentName name() {
        return name;
    }

    public CostCenterCode costCenterCode() {
        return costCenterCode;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    private static <T> T required(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
