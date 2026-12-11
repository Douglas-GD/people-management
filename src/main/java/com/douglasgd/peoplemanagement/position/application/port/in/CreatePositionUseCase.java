package com.douglasgd.peoplemanagement.position.application.port.in;

import com.douglasgd.peoplemanagement.position.application.command.CreatePositionCommand;
import com.douglasgd.peoplemanagement.position.application.result.PositionResult;

public interface CreatePositionUseCase {

    PositionResult execute(CreatePositionCommand command);
}
