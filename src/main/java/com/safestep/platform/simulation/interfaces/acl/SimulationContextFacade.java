package com.safestep.platform.simulation.interfaces.acl;

import java.time.Instant;
import java.util.List;

/**
 * Facade that exposes simulation context data of the medical simulation bounded context to other
 * contexts.
 */
public interface SimulationContextFacade {
  /** Returns the simulation attempts of the given user as snapshots. */
  List<AttemptSnapshot> attemptsByUsername(String username);

  /** Read-only snapshot (attempt snapshot) exposed through the medical simulation facade. */
  record AttemptSnapshot(
      String id,
      String simulationSlug,
      int score,
      int totalSteps,
      int correctSteps,
      long timeElapsed,
      Instant completedAt,
      List<String> errors) {}
}
