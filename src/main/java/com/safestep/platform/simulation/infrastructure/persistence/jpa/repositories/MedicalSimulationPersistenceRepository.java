package com.safestep.platform.simulation.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.simulation.infrastructure.persistence.jpa.entities.MedicalSimulationPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalSimulationPersistenceRepository
    extends JpaRepository<MedicalSimulationPersistenceEntity, Long> {
  Optional<MedicalSimulationPersistenceEntity> findBySlug(String slug);

  boolean existsBySlug(String slug);
}
