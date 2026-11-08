package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.EmergencyKitPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the emergency kit persistence entity. */
public interface EmergencyKitPersistenceRepository
    extends JpaRepository<EmergencyKitPersistenceEntity, Long> {
  /** Checks whether a emergency kit exists for the given external id. */
  boolean existsByExternalId(String id);
}
