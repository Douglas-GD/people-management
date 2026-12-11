package com.douglasgd.peoplemanagement.department.infrastructure.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface DepartmentJpaRepository extends JpaRepository<DepartmentJpaEntity, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByCostCenterCode(String costCenterCode);
}
