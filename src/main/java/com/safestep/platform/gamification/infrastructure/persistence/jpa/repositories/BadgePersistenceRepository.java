package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.BadgePersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BadgePersistenceRepository extends JpaRepository<BadgePersistenceEntity, Long> {
  Optional<BadgePersistenceEntity> findByExternalId(String id);

  boolean existsByExternalId(String id);
}
