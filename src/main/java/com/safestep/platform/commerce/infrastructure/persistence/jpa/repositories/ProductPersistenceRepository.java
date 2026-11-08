package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.ProductPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductPersistenceRepository
    extends JpaRepository<ProductPersistenceEntity, Long> {
  Optional<ProductPersistenceEntity> findByExternalId(String id);

  boolean existsByExternalId(String id);
}
