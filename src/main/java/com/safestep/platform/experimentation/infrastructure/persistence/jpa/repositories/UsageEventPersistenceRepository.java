package com.safestep.platform.experimentation.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.experimentation.infrastructure.persistence.jpa.entities.UsageEventPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the usage event persistence entity. */
public interface UsageEventPersistenceRepository
    extends JpaRepository<UsageEventPersistenceEntity, Long> {
  /** Checks whether an event with the given identifier exists. */
  boolean existsByEventId(String eventId);
}
