package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.PlayerProgressPersistenceEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the player progress persistence entity. */
public interface PlayerProgressPersistenceRepository
    extends JpaRepository<PlayerProgressPersistenceEntity, Long> {
  /** Finds the player progress persistence entity by username. */
  Optional<PlayerProgressPersistenceEntity> findByUsername(String username);

  /** Finds all player progress persistence entities ordered by xp descending. */
  List<PlayerProgressPersistenceEntity> findAllByOrderByXpDesc();
}
