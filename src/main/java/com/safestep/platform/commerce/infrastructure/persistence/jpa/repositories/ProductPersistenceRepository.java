package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.ProductPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the product persistence entity. */
public interface ProductPersistenceRepository
    extends JpaRepository<ProductPersistenceEntity, Long> {
  /** Finds the product persistence entity by external id. */
  Optional<ProductPersistenceEntity> findByExternalId(String id);

  /** Checks whether a product exists for the given external id. */
  boolean existsByExternalId(String id);
}
