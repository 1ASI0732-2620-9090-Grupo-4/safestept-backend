package com.safestep.platform.commerce.domain.model.commands;

import com.safestep.platform.commerce.domain.model.aggregates.Coupon;

/** Command to update coupon. */
public record UpdateCouponCommand(String couponId, Coupon coupon) {}
