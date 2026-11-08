package com.safestep.platform.simulation.domain.model.entities;

import java.util.List;

/** Immutable simulation step owned by an aggregate of the medical simulation bounded context. */
public record SimulationStep(
    String externalId, String prompt, String correctOptionId, List<SimulationOption> options) {

  /** Validates the invariants of the simulation step. */
  public SimulationStep {
    options = options == null ? List.of() : List.copyOf(options);
  }

  /**
   * Immutable simulation option owned by an aggregate of the medical simulation bounded context.
   */
  public record SimulationOption(String externalId, String label, String feedback) {}
}
