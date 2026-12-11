package com.douglasgd.peoplemanagement.position.infrastructure.persistence;

import com.douglasgd.peoplemanagement.audit.infrastructure.AuditOutboxWriter;
import com.douglasgd.peoplemanagement.position.application.port.out.PositionPersistencePort;
import com.douglasgd.peoplemanagement.position.domain.model.Position;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import com.douglasgd.peoplemanagement.position.domain.valueobject.PositionTitle;
import com.douglasgd.peoplemanagement.shared.infrastructure.persistence.PersistenceExceptionMapper;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class PositionPersistenceAdapter implements PositionPersistencePort {

    private final PositionJpaRepository repository;
    private final AuditOutboxWriter auditOutboxWriter;

    public PositionPersistenceAdapter(PositionJpaRepository repository, AuditOutboxWriter auditOutboxWriter) {
        this.repository = repository;
        this.auditOutboxWriter = auditOutboxWriter;
    }

    @Override
    public boolean isTitleAndLevelAvailable(PositionTitle title, PositionLevel level) {
        return !repository.existsByTitleAndLevel(title.value(), level);
    }

    @Override
    public void save(Position position) {
        try {
            PositionJpaEntity persisted = repository.saveAndFlush(PositionJpaEntity.from(position));
            auditOutboxWriter.record("Position", persisted.id(), persisted.version(), "INSERT", persisted.updatedAt(),
                    UUID.randomUUID(), Map.of("id", persisted.id(), "title", persisted.title(),
                            "level", persisted.level().name(), "createdAt", persisted.createdAt(),
                            "updatedAt", persisted.updatedAt(), "version", persisted.version()));
        } catch (RuntimeException exception) {
            throw PersistenceExceptionMapper.map(exception);
        }
    }
}
