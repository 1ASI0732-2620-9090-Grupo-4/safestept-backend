package com.safestep.platform.simulation.domain.repositories;

import com.safestep.platform.simulation.domain.model.aggregates.SimulationAttempt;
import java.util.List;

/** Repository contract for the simulation attempt aggregate. */
public interface SimulationAttemptRepository {
  /** Saves the given simulation attempt. */
  SimulationAttempt save(SimulationAttempt attempt);

  /** Finds the simulation attempts by username. */
  List<SimulationAttempt> findByUsername(String username);

  /** Checks whether a simulation attempt exists for the given external id. */
  boolean existsByExternalId(String externalId);
}
