package com.safestep.platform.simulation.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.simulation.infrastructure.persistence.jpa.entities.MedicalSimulationPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the medical simulation persistence entity. */
public interface MedicalSimulationPersistenceRepository
    extends JpaRepository<MedicalSimulationPersistenceEntity, Long> {
  /** Finds the medical simulation persistence entity by slug. */
  Optional<MedicalSimulationPersistenceEntity> findBySlug(String slug);

  /** Checks whether a medical simulation exists for the given slug. */
  boolean existsBySlug(String slug);
}
