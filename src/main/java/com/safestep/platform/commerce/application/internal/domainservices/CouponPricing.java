package com.safestep.platform.commerce.application.internal.domainservices;

import com.safestep.platform.commerce.domain.model.aggregates.Coupon;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentDefinition;
import com.safestep.platform.experimentation.interfaces.acl.ExperimentationContextFacade;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Decides the price in SafeCoins that a user pays for a coupon. Every coupon costs its catalog
 * price, except the first coupon (5 percent off the whole store), whose price depends on the
 * variant of the coupon price experiment (question Q7 of the report): 100, 150 or 200 SafeCoins.
 */
@Component
public class CouponPricing {
  /** External identifier of the coupon whose price is tested. */
  public static final String FIRST_COUPON = "cpn-5";

  private static final Map<String, Integer> PRICE_BY_VARIANT = Map.of("A", 100, "C", 200);

  private final ExperimentationContextFacade experiments;

  /** Creates the component with the experimentation facade. */
  public CouponPricing(ExperimentationContextFacade experiments) {
    this.experiments = experiments;
  }

  /**
   * Returns the price the user pays for the coupon.
   *
   * @param coupon coupon to price
   * @param username user that sees or redeems the coupon
   * @param eligible whether the user can take part in experiments (signed in and not an
   *     administrator)
   * @return the catalog price, or the price of the user's variant for the first coupon
   */
  public int priceFor(Coupon coupon, String username, boolean eligible) {
    if (!FIRST_COUPON.equals(coupon.getExternalId())) {
      return coupon.getCostCoins();
    }
    var variant = experiments.variantFor(username, eligible, ExperimentDefinition.COUPON_PRICE);
    return PRICE_BY_VARIANT.getOrDefault(variant, coupon.getCostCoins());
  }
}
