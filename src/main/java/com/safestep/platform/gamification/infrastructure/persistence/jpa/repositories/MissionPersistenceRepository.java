package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.MissionPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MissionPersistenceRepository
    extends JpaRepository<MissionPersistenceEntity, Long> {
  Optional<MissionPersistenceEntity> findByExternalId(String id);

  boolean existsByExternalId(String id);
}
