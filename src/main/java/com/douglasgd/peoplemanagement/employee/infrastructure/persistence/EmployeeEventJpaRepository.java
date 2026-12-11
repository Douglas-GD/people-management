package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeEventJpaRepository extends JpaRepository<EmployeeEventJpaEntity, UUID> {
}
