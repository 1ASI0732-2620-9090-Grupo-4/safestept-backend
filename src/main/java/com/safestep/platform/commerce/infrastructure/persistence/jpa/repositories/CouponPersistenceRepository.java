package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.CouponPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the coupon persistence entity. */
public interface CouponPersistenceRepository extends JpaRepository<CouponPersistenceEntity, Long> {
  /** Finds the coupon persistence entity by external id. */
  Optional<CouponPersistenceEntity> findByExternalId(String id);

  /** Checks whether a coupon exists for the given external id. */
  boolean existsByExternalId(String id);
}
