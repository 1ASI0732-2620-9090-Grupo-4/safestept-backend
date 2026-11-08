package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.MissionPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the mission persistence entity. */
public interface MissionPersistenceRepository
    extends JpaRepository<MissionPersistenceEntity, Long> {
  /** Finds the mission persistence entity by external id. */
  Optional<MissionPersistenceEntity> findByExternalId(String id);

  /** Checks whether a mission exists for the given external id. */
  boolean existsByExternalId(String id);
}
