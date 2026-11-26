package com.safestep.platform.commerce.domain.repositories;

import com.safestep.platform.commerce.domain.model.aggregates.RedeemedCoupon;
import java.util.List;
import java.util.Optional;

/** Repository contract for the redeemed coupon aggregate. */
public interface RedeemedCouponRepository {
  /** Finds the redeemed coupon by external id. */
  Optional<RedeemedCoupon> findByExternalId(String id);

  /** Finds the redeemed coupons by username. */
  List<RedeemedCoupon> findByUsername(String username);

  /** Saves the given redeemed coupon. */
  RedeemedCoupon save(RedeemedCoupon value);

  /** Checks whether a redeemed coupon exists for the given external id. */
  boolean existsByExternalId(String id);
}
