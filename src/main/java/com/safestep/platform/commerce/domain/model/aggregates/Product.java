package com.safestep.platform.commerce.domain.model.aggregates;

import com.safestep.platform.commerce.domain.model.valueobjects.CommerceValueObjects.Money;
import com.safestep.platform.commerce.domain.model.valueobjects.CommerceValueObjects.Stock;
import com.safestep.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import java.math.BigDecimal;
import java.util.List;

/** Aggregate root that models the product of the commerce bounded context. */
public class Product extends AbstractDomainAggregateRoot<Product> {
  private Long id;
  private final String externalId;
  private final String name;
  private final String category;
  private final String type;
  private final String imageUrl;
  private final String description;
  private final BigDecimal price;
  private final BigDecimal oldPrice;
  private final double rating;
  private int stock;
  private final List<String> tags;

  /** Creates a new {@code Product} with the given values. */
  public Product(
      Long id,
      String externalId,
      String name,
      String category,
      String type,
      BigDecimal price,
      BigDecimal oldPrice,
      double rating,
      int stock,
      String imageUrl,
      String description,
      List<String> tags) {
    this.id = id;
    this.externalId = externalId;
    this.name = name;
    this.category = category;
    this.type = type;
    this.price = new Money(price).value();
    this.oldPrice = oldPrice == null ? null : new Money(oldPrice).value();
    this.rating = rating;
    this.stock = new Stock(stock).value();
    this.imageUrl = imageUrl;
    this.description = description;
    this.tags = tags == null ? List.of() : List.copyOf(tags);
  }

  /**
   * Reduces the available stock by the given quantity, rejecting quantities below 1 or above the
   * stock.
   */
  public void reduceStock(int quantity) {
    if (quantity < 1 || quantity > stock) {
      throw new IllegalArgumentException("Insufficient stock");
    }
    stock -= quantity;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long v) {
    id = v;
  }

  public String getExternalId() {
    return externalId;
  }

  public String getName() {
    return name;
  }

  public String getCategory() {
    return category;
  }

  public String getType() {
    return type;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public BigDecimal getOldPrice() {
    return oldPrice;
  }

  public double getRating() {
    return rating;
  }

  public int getStock() {
    return stock;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public String getDescription() {
    return description;
  }

  public List<String> getTags() {
    return tags;
  }
}
