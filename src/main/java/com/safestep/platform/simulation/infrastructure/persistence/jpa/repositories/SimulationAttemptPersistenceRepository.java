package com.safestep.platform.simulation.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.simulation.infrastructure.persistence.jpa.entities.SimulationAttemptPersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the simulation attempt persistence entity. */
public interface SimulationAttemptPersistenceRepository
    extends JpaRepository<SimulationAttemptPersistenceEntity, Long> {
  /** Finds the simulation attempt persistence entities by username. */
  List<SimulationAttemptPersistenceEntity> findByUsernameOrderByStartedAtDesc(String username);

  /** Checks whether a simulation attempt exists for the given external id. */
  boolean existsByExternalId(String externalId);
}
