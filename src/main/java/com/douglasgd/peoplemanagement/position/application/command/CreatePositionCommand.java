package com.douglasgd.peoplemanagement.position.application.command;

import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;

/** Application input for position creation. */
public record CreatePositionCommand(String title, PositionLevel level) {
}
