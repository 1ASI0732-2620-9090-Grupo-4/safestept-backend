package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.RedeemedCouponPersistenceEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the redeemed coupon persistence entity. */
public interface RedeemedCouponPersistenceRepository
    extends JpaRepository<RedeemedCouponPersistenceEntity, Long> {
  /** Finds the redeemed coupon persistence entity by external id. */
  Optional<RedeemedCouponPersistenceEntity> findByExternalId(String id);

  /** Finds the redeemed coupon persistence entities by username. */
  List<RedeemedCouponPersistenceEntity> findByUsernameOrderByRedeemedAtDesc(String username);

  /** Checks whether a redeemed coupon exists for the given external id. */
  boolean existsByExternalId(String id);
}
