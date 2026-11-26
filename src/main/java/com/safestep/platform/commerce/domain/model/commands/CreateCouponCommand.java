package com.safestep.platform.commerce.domain.model.commands;

import com.safestep.platform.commerce.domain.model.aggregates.Coupon;

/** Command to create coupon. */
public record CreateCouponCommand(Coupon coupon) {}
