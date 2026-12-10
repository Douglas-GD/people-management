package com.douglasgd.peoplemanagement.department.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.douglasgd.peoplemanagement.department.domain.valueobject.CostCenterCode;
import com.douglasgd.peoplemanagement.department.domain.valueobject.DepartmentName;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DepartmentTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-10T10:00:00Z");

    @Test
    void shouldCreateDepartmentWithMatchingTimestamps() {
        Department department = Department.create(
                new DepartmentId(UUID.randomUUID()),
                new DepartmentName("People"),
                new CostCenterCode("CC-001"),
                CREATED_AT);

        assertEquals(CREATED_AT, department.createdAt());
        assertEquals(CREATED_AT, department.updatedAt());
    }

    @Test
    void shouldReconstituteDepartmentWithExistingTimestamps() {
        Instant updatedAt = CREATED_AT.plusSeconds(1);

        Department department = Department.reconstitute(
                new DepartmentId(UUID.randomUUID()),
                new DepartmentName("People"),
                new CostCenterCode("CC-001"),
                CREATED_AT,
                updatedAt);

        assertEquals(updatedAt, department.updatedAt());
    }

    @Test
    void shouldRejectDepartmentWithUpdateBeforeCreation() {
        assertThrows(IllegalArgumentException.class, () -> Department.reconstitute(
                new DepartmentId(UUID.randomUUID()),
                new DepartmentName("People"),
                new CostCenterCode("CC-001"),
                CREATED_AT,
                CREATED_AT.minusSeconds(1)));
    }
}
