package com.douglasgd.peoplemanagement.position.infrastructure.persistence;

import com.douglasgd.peoplemanagement.employee.application.port.out.PositionLookupPort;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import org.springframework.stereotype.Repository;

@Repository
public class PositionLookupAdapter implements PositionLookupPort {

    private final PositionJpaRepository repository;

    public PositionLookupAdapter(PositionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existsById(PositionId positionId) {
        return repository.existsById(positionId.value());
    }
}
