package com.douglasgd.peoplemanagement.position.infrastructure.persistence;

import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PositionJpaRepository extends JpaRepository<PositionJpaEntity, UUID> {

    boolean existsByTitleAndLevel(String title, PositionLevel level);
}
