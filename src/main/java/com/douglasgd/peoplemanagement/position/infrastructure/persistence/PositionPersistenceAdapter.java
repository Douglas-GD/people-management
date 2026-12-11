package com.douglasgd.peoplemanagement.position.infrastructure.persistence;

import com.douglasgd.peoplemanagement.position.application.port.out.PositionPersistencePort;
import com.douglasgd.peoplemanagement.position.domain.model.Position;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import com.douglasgd.peoplemanagement.position.domain.valueobject.PositionTitle;
import com.douglasgd.peoplemanagement.shared.infrastructure.persistence.PersistenceExceptionMapper;
import org.springframework.stereotype.Repository;

@Repository
public class PositionPersistenceAdapter implements PositionPersistencePort {

    private final PositionJpaRepository repository;

    public PositionPersistenceAdapter(PositionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean isTitleAndLevelAvailable(PositionTitle title, PositionLevel level) {
        return !repository.existsByTitleAndLevel(title.value(), level);
    }

    @Override
    public void save(Position position) {
        try {
            repository.saveAndFlush(PositionJpaEntity.from(position));
        } catch (RuntimeException exception) {
            throw PersistenceExceptionMapper.map(exception);
        }
    }
}
