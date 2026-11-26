package com.safestep.platform.commerce.domain.model.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Value objects of the commerce bounded context. */
public final class CommerceValueObjects {
  private CommerceValueObjects() {}

  /** Value object that represents the money. */
  public record Money(BigDecimal value) {
    /** Validates the invariants of the money. */
    public Money {
      if (value == null || value.signum() < 0) {
        throw new IllegalArgumentException("Money cannot be negative");
      }
      value = value.setScale(2, RoundingMode.HALF_UP);
    }
  }

  /** Value object that represents the stock. */
  public record Stock(int value) {
    /** Validates the invariants of the stock. */
    public Stock {
      if (value < 0) {
        throw new IllegalArgumentException("Stock cannot be negative");
      }
    }
  }

  /** Enumeration of the order status values. */
  public enum OrderStatus {
    PENDING,
    PAYMENT_PENDING,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    PAYMENT_FAILED;

    /**
     * Resolves the order status that matches the given text, using a default value when it is null
     * or unknown.
     */
    public static OrderStatus from(String v) {
      if (v == null) {
        return PENDING;
      }
      var n = v.toUpperCase();
      if (n.contains("PAYMENT_PENDING")) {
        return PAYMENT_PENDING;
      }
      if (n.contains("COMPR") || n.contains("PAID")) {
        return PAID;
      }
      if (n.contains("ENVI") || n.contains("SHIP")) {
        return SHIPPED;
      }
      if (n.contains("ENTREG") || n.contains("DELIVER")) {
        return DELIVERED;
      }
      if (n.contains("CANCEL")) {
        return CANCELLED;
      }
      if (n.contains("PAYMENT_FAILED") || n.contains("FAILED")) {
        return PAYMENT_FAILED;
      }
      return PENDING;
    }
  }

  /** Enumeration of the payment status values. */
  public enum PaymentStatus {
    NONE,
    PENDING,
    PAID,
    FAILED,
    CANCELLED;

    /**
     * Resolves the payment status that matches the given text, using a default value when it is
     * null or unknown.
     */
    public static PaymentStatus from(String v) {
      if (v == null || v.isBlank()) {
        return NONE;
      }
      try {
        return valueOf(v.toUpperCase());
      } catch (Exception e) {
        return NONE;
      }
    }
  }

  /** Enumeration of the product type values. */
  public enum ProductType {
    PRODUCT,
    KIT,
    SERVICE;

    /**
     * Resolves the product type that matches the given text, using a default value when it is null
     * or unknown.
     */
    public static ProductType from(String v) {
      if (v == null) {
        return PRODUCT;
      }
      try {
        return valueOf(v.toUpperCase());
      } catch (Exception e) {
        return PRODUCT;
      }
    }
  }

  /** Enumeration of the coupon type values. */
  public enum CouponType {
    PERCENTAGE_OFF,
    PERCENTAGE_OFF_MIN_PURCHASE;

    /**
     * Resolves the coupon type that matches the given text, using a default value when it is null
     * or unknown.
     */
    public static CouponType from(String v) {
      if (v == null) {
        return PERCENTAGE_OFF;
      }
      try {
        return valueOf(v.toUpperCase());
      } catch (Exception e) {
        return PERCENTAGE_OFF;
      }
    }
  }

  /** Enumeration of the redemption status values. */
  public enum RedemptionStatus {
    AVAILABLE,
    USED;

    /**
     * Resolves the redemption status that matches the given text, using a default value when it is
     * null or unknown.
     */
    public static RedemptionStatus from(String v) {
      if (v == null) {
        return AVAILABLE;
      }
      try {
        return valueOf(v.toUpperCase());
      } catch (Exception e) {
        return AVAILABLE;
      }
    }
  }
}
