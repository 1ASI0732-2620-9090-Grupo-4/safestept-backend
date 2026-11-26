package com.safestep.platform.commerce.infrastructure.persistence.jpa.entities;

import com.safestep.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** JPA entity that stores the coupon data. */
@Entity
@Table(name = "coupons")
public class CouponPersistenceEntity extends AuditableAbstractPersistenceEntity {
  @Column(unique = true, nullable = false)
  private String externalId;

  private String title;
  private int costCoins;
  private String type;
  private int discountPercentage;
  private BigDecimal minPurchaseAmount;

  public String getExternalId() {
    return externalId;
  }

  public void setExternalId(String v) {
    externalId = v;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String v) {
    title = v;
  }

  public int getCostCoins() {
    return costCoins;
  }

  public void setCostCoins(int v) {
    costCoins = v;
  }

  public String getType() {
    return type;
  }

  public void setType(String v) {
    type = v;
  }

  public int getDiscountPercentage() {
    return discountPercentage;
  }

  public void setDiscountPercentage(int v) {
    discountPercentage = v;
  }

  public BigDecimal getMinPurchaseAmount() {
    return minPurchaseAmount;
  }

  public void setMinPurchaseAmount(BigDecimal v) {
    minPurchaseAmount = v;
  }
}
