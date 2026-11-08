package com.safestep.platform.simulation.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.simulation.infrastructure.persistence.jpa.entities.SimulationAttemptPersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SimulationAttemptPersistenceRepository
    extends JpaRepository<SimulationAttemptPersistenceEntity, Long> {
  List<SimulationAttemptPersistenceEntity> findByUsernameOrderByStartedAtDesc(String username);

  boolean existsByExternalId(String externalId);
}
