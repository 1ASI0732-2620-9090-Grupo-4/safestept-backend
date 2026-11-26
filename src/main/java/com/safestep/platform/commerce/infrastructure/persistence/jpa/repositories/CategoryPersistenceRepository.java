package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.CategoryPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the category persistence entity. */
public interface CategoryPersistenceRepository
    extends JpaRepository<CategoryPersistenceEntity, Long> {
  /** Checks whether a category exists for the given external id. */
  boolean existsByExternalId(String id);
}
