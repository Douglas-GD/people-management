package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** Read-only employee-module projection used only for department-name search. */
@Entity
@Table(name = "departments")
public class DepartmentReferenceJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    protected DepartmentReferenceJpaEntity() {
    }
}
