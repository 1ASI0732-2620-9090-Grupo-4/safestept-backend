package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.CartItemPersistenceEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the cart item persistence entity. */
public interface CartItemPersistenceRepository
    extends JpaRepository<CartItemPersistenceEntity, Long> {
  /** Finds the cart item persistence entities by username. */
  List<CartItemPersistenceEntity> findByUsername(String u);

  /** Finds the cart item persistence entity by external id and username. */
  Optional<CartItemPersistenceEntity> findByExternalIdAndUsername(String id, String u);

  /** Checks whether a cart item exists for the given external id. */
  boolean existsByExternalId(String id);

  /** Deletes the cart items matching the given username. */
  void deleteByUsername(String u);
}
