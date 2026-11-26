package com.safestep.platform.commerce.domain.model.entities;

import java.math.BigDecimal;

/** Immutable order item owned by an aggregate of the commerce bounded context. */
public record OrderItem(String productId, String productName, BigDecimal unitPrice, int quantity) {
  /** Validates the invariants of the order item. */
  public OrderItem {
    if (quantity < 1) {
      throw new IllegalArgumentException("Quantity must be at least one");
    }
  }

  /** Returns the unit price multiplied by the quantity. */
  public BigDecimal subtotal() {
    return unitPrice.multiply(BigDecimal.valueOf(quantity));
  }
}
