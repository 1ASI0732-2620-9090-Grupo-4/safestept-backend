package com.safestep.platform.commerce.interfaces.rest.resources;

import java.time.Instant;

/** REST resource for cart item. */
public record CartItemResource(
    String id, String userId, String productId, int quantity, Instant addedAt) {}
