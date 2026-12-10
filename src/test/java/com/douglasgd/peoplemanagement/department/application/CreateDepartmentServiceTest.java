package com.douglasgd.peoplemanagement.department.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.douglasgd.peoplemanagement.department.application.command.CreateDepartmentCommand;
import com.douglasgd.peoplemanagement.department.application.port.out.DepartmentPersistencePort;
import com.douglasgd.peoplemanagement.department.domain.model.Department;
import com.douglasgd.peoplemanagement.department.domain.service.DepartmentUniquenessPolicy;
import com.douglasgd.peoplemanagement.department.domain.valueobject.CostCenterCode;
import com.douglasgd.peoplemanagement.department.domain.valueobject.DepartmentName;
import com.douglasgd.peoplemanagement.shared.application.exception.BusinessConflictException;
import com.douglasgd.peoplemanagement.shared.application.CountingTransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.ImmediateTransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.port.out.CurrentTimeProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.port.out.UuidGenerator;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CreateDepartmentServiceTest {

    @Test
    void shouldCreateAndPersistAvailableDepartment() {
        RecordingPort port = new RecordingPort(true, true);
        CreateDepartmentService service = service(port);

        service.execute(new CreateDepartmentCommand("People", "CC-001"));

        assertEquals(1, port.saveCount);
    }

    @Test
    void shouldRejectConflictWithoutSavingDepartment() {
        RecordingPort port = new RecordingPort(false, true);

        assertThrows(BusinessConflictException.class,
                () -> service(port).execute(new CreateDepartmentCommand("People", "CC-001")));

        assertEquals(0, port.saveCount);
    }

    @Test
    void shouldExecuteDepartmentCreationInsideTransactionRunner() {
        RecordingPort port = new RecordingPort(true, true);
        CountingTransactionRunner transactionRunner = new CountingTransactionRunner();
        CreateDepartmentService service = new CreateDepartmentService(
                port, new DepartmentUniquenessPolicy(), UUID::randomUUID,
                () -> Instant.parse("2026-12-10T10:00:00Z"), transactionRunner);

        service.execute(new CreateDepartmentCommand("People", "CC-001"));

        assertEquals(1, transactionRunner.executionCount());
    }

    private static CreateDepartmentService service(RecordingPort port) {
        TransactionRunner transactionRunner = new ImmediateTransactionRunner();
        CurrentTimeProvider timeProvider = () -> Instant.parse("2026-12-10T10:00:00Z");
        UuidGenerator uuidGenerator = UUID::randomUUID;
        return new CreateDepartmentService(port, new DepartmentUniquenessPolicy(), uuidGenerator, timeProvider, transactionRunner);
    }

    private static final class RecordingPort implements DepartmentPersistencePort {
        private final boolean nameAvailable;
        private final boolean codeAvailable;
        private int saveCount;

        private RecordingPort(boolean nameAvailable, boolean codeAvailable) {
            this.nameAvailable = nameAvailable;
            this.codeAvailable = codeAvailable;
        }

        @Override
        public boolean isNameAvailable(DepartmentName name) {
            return nameAvailable;
        }

        @Override
        public boolean isCostCenterCodeAvailable(CostCenterCode costCenterCode) {
            return codeAvailable;
        }

        @Override
        public void save(Department department) {
            saveCount++;
        }
    }
}
