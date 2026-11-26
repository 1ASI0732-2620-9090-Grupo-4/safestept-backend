package com.safestep.platform.commerce.domain.model.commands;

/** Command to redeem coupon. */
public record RedeemCouponCommand(String username, String couponId) {}
