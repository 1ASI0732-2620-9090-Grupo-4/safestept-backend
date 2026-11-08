package com.safestep.platform.simulation.domain.repositories;

import com.safestep.platform.simulation.domain.model.aggregates.MedicalSimulation;
import java.util.List;
import java.util.Optional;

/** Repository contract for the medical simulation aggregate. */
public interface MedicalSimulationRepository {
  /** Finds all medical simulations. */
  List<MedicalSimulation> findAll();

  /** Finds the medical simulation by slug. */
  Optional<MedicalSimulation> findBySlug(String slug);

  /** Saves the given medical simulation. */
  MedicalSimulation save(MedicalSimulation simulation);

  /** Checks whether a medical simulation exists for the given slug. */
  boolean existsBySlug(String slug);

  /** Deletes the given medical simulation. */
  void delete(MedicalSimulation simulation);
}
