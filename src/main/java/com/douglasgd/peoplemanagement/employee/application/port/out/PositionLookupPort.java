package com.douglasgd.peoplemanagement.employee.application.port.out;

import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;

public interface PositionLookupPort {

    boolean existsById(PositionId positionId);
}
