package com.douglasgd.peoplemanagement.position.application.port.out;

import com.douglasgd.peoplemanagement.position.domain.model.Position;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import com.douglasgd.peoplemanagement.position.domain.valueobject.PositionTitle;

public interface PositionPersistencePort {

    boolean isTitleAndLevelAvailable(PositionTitle title, PositionLevel level);

    void save(Position position);
}
