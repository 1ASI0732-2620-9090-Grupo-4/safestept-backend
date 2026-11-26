package com.safestep.platform.commerce.domain.repositories;

import com.safestep.platform.commerce.domain.model.aggregates.Coupon;
import java.util.List;
import java.util.Optional;

/** Repository contract for the coupon aggregate. */
public interface CouponRepository {
  /** Finds all coupons. */
  List<Coupon> findAll();

  /** Finds the coupon by external id. */
  Optional<Coupon> findByExternalId(String id);

  /** Saves the given coupon. */
  Coupon save(Coupon coupon);

  /** Checks whether a coupon exists for the given external id. */
  boolean existsByExternalId(String id);

  /** Deletes the given coupon. */
  void delete(Coupon coupon);
}
