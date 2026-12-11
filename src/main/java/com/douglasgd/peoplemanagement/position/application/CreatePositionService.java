package com.douglasgd.peoplemanagement.position.application;

import com.douglasgd.peoplemanagement.position.application.command.CreatePositionCommand;
import com.douglasgd.peoplemanagement.position.application.port.in.CreatePositionUseCase;
import com.douglasgd.peoplemanagement.position.application.port.out.PositionPersistencePort;
import com.douglasgd.peoplemanagement.position.application.result.PositionResult;
import com.douglasgd.peoplemanagement.position.domain.model.Position;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import com.douglasgd.peoplemanagement.position.domain.service.PositionUniquenessPolicy;
import com.douglasgd.peoplemanagement.position.domain.valueobject.PositionTitle;
import com.douglasgd.peoplemanagement.shared.application.exception.BusinessConflictException;
import com.douglasgd.peoplemanagement.shared.application.port.out.CurrentTimeProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.port.out.UuidGenerator;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;

/** Coordinates position creation without depending on persistence technology. */
public final class CreatePositionService implements CreatePositionUseCase {

    private final PositionPersistencePort positionPersistencePort;
    private final PositionUniquenessPolicy uniquenessPolicy;
    private final UuidGenerator uuidGenerator;
    private final CurrentTimeProvider currentTimeProvider;
    private final TransactionRunner transactionRunner;

    public CreatePositionService(
            PositionPersistencePort positionPersistencePort,
            PositionUniquenessPolicy uniquenessPolicy,
            UuidGenerator uuidGenerator,
            CurrentTimeProvider currentTimeProvider,
            TransactionRunner transactionRunner) {
        this.positionPersistencePort = positionPersistencePort;
        this.uniquenessPolicy = uniquenessPolicy;
        this.uuidGenerator = uuidGenerator;
        this.currentTimeProvider = currentTimeProvider;
        this.transactionRunner = transactionRunner;
    }

    @Override
    public PositionResult execute(CreatePositionCommand command) {
        return transactionRunner.execute(() -> {
            PositionTitle title = new PositionTitle(command.title());
            PositionLevel level = command.level();
            boolean titleAndLevelAvailable = positionPersistencePort.isTitleAndLevelAvailable(title, level);
            validateAvailability(titleAndLevelAvailable);

            Position position = Position.create(
                    new PositionId(uuidGenerator.next()), title, level, currentTimeProvider.now());
            positionPersistencePort.save(position);
            return PositionResult.from(position);
        });
    }

    private void validateAvailability(boolean titleAndLevelAvailable) {
        try {
            uniquenessPolicy.validate(titleAndLevelAvailable);
        } catch (IllegalStateException exception) {
            throw new BusinessConflictException(exception.getMessage());
        }
    }
}
