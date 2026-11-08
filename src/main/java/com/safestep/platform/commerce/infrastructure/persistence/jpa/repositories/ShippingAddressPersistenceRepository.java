package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.ShippingAddressPersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShippingAddressPersistenceRepository
    extends JpaRepository<ShippingAddressPersistenceEntity, Long> {
  boolean existsByExternalId(String id);

  List<ShippingAddressPersistenceEntity> findByUsername(String username);
}
