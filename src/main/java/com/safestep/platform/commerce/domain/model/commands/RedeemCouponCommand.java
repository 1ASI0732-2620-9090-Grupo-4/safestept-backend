package com.safestep.platform.commerce.domain.model.commands;

/**
 * Command to redeem coupon.
 *
 * @param username user that redeems the coupon
 * @param couponId external identifier of the coupon
 * @param priceCoins price in SafeCoins to charge, or {@code null} to charge the catalog price; it
 *     differs from the catalog price when the user takes part in the coupon price experiment
 */
public record RedeemCouponCommand(String username, String couponId, Integer priceCoins) {

  /** Creates a command that charges the catalog price of the coupon. */
  public RedeemCouponCommand(String username, String couponId) {
    this(username, couponId, null);
  }
}
