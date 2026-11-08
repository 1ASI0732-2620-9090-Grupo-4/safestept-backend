package com.safestep.platform.commerce.domain.model.commands;

/** Command to create order. */
public record CreateOrderCommand(String username, String status, String redeemedCouponExternalId) {}
