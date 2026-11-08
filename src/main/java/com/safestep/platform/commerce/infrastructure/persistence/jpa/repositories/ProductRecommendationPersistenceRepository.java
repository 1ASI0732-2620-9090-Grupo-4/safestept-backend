package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.ProductRecommendationPersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the product recommendation persistence entity. */
public interface ProductRecommendationPersistenceRepository
    extends JpaRepository<ProductRecommendationPersistenceEntity, Long> {
  /** Checks whether a product recommendation exists for the given external id. */
  boolean existsByExternalId(String id);

  /** Finds the product recommendation persistence entities by username. */
  List<ProductRecommendationPersistenceEntity> findByUsername(String username);
}
