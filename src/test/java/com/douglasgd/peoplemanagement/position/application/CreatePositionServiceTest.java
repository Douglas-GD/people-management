package com.douglasgd.peoplemanagement.position.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.douglasgd.peoplemanagement.position.application.command.CreatePositionCommand;
import com.douglasgd.peoplemanagement.position.application.port.out.PositionPersistencePort;
import com.douglasgd.peoplemanagement.position.domain.model.Position;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import com.douglasgd.peoplemanagement.position.domain.service.PositionUniquenessPolicy;
import com.douglasgd.peoplemanagement.position.domain.valueobject.PositionTitle;
import com.douglasgd.peoplemanagement.shared.application.exception.BusinessConflictException;
import com.douglasgd.peoplemanagement.shared.application.CountingTransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.ImmediateTransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.port.out.CurrentTimeProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.port.out.UuidGenerator;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CreatePositionServiceTest {

    @Test
    void shouldCreateAndPersistAvailablePosition() {
        RecordingPort port = new RecordingPort(true);

        service(port).execute(new CreatePositionCommand("Engineer", PositionLevel.SENIOR));

        assertEquals(1, port.saveCount);
    }

    @Test
    void shouldRejectConflictWithoutSavingPosition() {
        RecordingPort port = new RecordingPort(false);

        assertThrows(BusinessConflictException.class,
                () -> service(port).execute(new CreatePositionCommand("Engineer", PositionLevel.SENIOR)));

        assertEquals(0, port.saveCount);
    }

    @Test
    void shouldExecutePositionCreationInsideTransactionRunner() {
        RecordingPort port = new RecordingPort(true);
        CountingTransactionRunner transactionRunner = new CountingTransactionRunner();
        CreatePositionService service = new CreatePositionService(
                port, new PositionUniquenessPolicy(), UUID::randomUUID,
                () -> Instant.parse("2026-12-10T10:00:00Z"), transactionRunner);

        service.execute(new CreatePositionCommand("Engineer", PositionLevel.SENIOR));

        assertEquals(1, transactionRunner.executionCount());
    }

    private static CreatePositionService service(RecordingPort port) {
        TransactionRunner transactionRunner = new ImmediateTransactionRunner();
        CurrentTimeProvider timeProvider = () -> Instant.parse("2026-12-10T10:00:00Z");
        UuidGenerator uuidGenerator = UUID::randomUUID;
        return new CreatePositionService(port, new PositionUniquenessPolicy(), uuidGenerator, timeProvider, transactionRunner);
    }

    private static final class RecordingPort implements PositionPersistencePort {
        private final boolean available;
        private int saveCount;

        private RecordingPort(boolean available) {
            this.available = available;
        }

        @Override
        public boolean isTitleAndLevelAvailable(PositionTitle title, PositionLevel level) {
            return available;
        }

        @Override
        public void save(Position position) {
            saveCount++;
        }
    }
}
