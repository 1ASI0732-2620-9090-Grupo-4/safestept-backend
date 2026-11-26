package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.ShippingAddressPersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the shipping address persistence entity. */
public interface ShippingAddressPersistenceRepository
    extends JpaRepository<ShippingAddressPersistenceEntity, Long> {
  /** Checks whether a shipping address exists for the given external id. */
  boolean existsByExternalId(String id);

  /** Finds the shipping address persistence entities by username. */
  List<ShippingAddressPersistenceEntity> findByUsername(String username);
}
