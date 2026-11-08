package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.BadgePersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the badge persistence entity. */
public interface BadgePersistenceRepository extends JpaRepository<BadgePersistenceEntity, Long> {
  /** Finds the badge persistence entity by external id. */
  Optional<BadgePersistenceEntity> findByExternalId(String id);

  /** Checks whether a badge exists for the given external id. */
  boolean existsByExternalId(String id);
}
