package com.safestep.platform.commerce.infrastructure.persistence.jpa.entities;

import com.safestep.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** JPA entity that stores the product data. */
@Entity
@Table(name = "products")
public class ProductPersistenceEntity extends AuditableAbstractPersistenceEntity {
  @Column(nullable = false, unique = true)
  private String externalId;

  private String name;
  private String category;
  private String type;
  private String imageUrl;

  @Column(length = 2000)
  private String description;

  private BigDecimal price;
  private BigDecimal oldPrice;
  private double rating;
  private int stock;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "product_tags", joinColumns = @JoinColumn(name = "product_id"))
  @Column(name = "tag")
  private List<String> tags = new ArrayList<>();

  public String getExternalId() {
    return externalId;
  }

  public void setExternalId(String v) {
    externalId = v;
  }

  public String getName() {
    return name;
  }

  public void setName(String v) {
    name = v;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String v) {
    category = v;
  }

  public String getType() {
    return type;
  }

  public void setType(String v) {
    type = v;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public void setImageUrl(String v) {
    imageUrl = v;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String v) {
    description = v;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public void setPrice(BigDecimal v) {
    price = v;
  }

  public BigDecimal getOldPrice() {
    return oldPrice;
  }

  public void setOldPrice(BigDecimal v) {
    oldPrice = v;
  }

  public double getRating() {
    return rating;
  }

  public void setRating(double v) {
    rating = v;
  }

  public int getStock() {
    return stock;
  }

  public void setStock(int v) {
    stock = v;
  }

  public List<String> getTags() {
    return tags;
  }

  public void setTags(List<String> v) {
    tags = v;
  }
}
