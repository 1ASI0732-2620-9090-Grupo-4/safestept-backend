package com.safestep.platform.commerce.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.commerce.domain.model.aggregates.Product;
import com.safestep.platform.commerce.domain.repositories.ProductRepository;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.ProductPersistenceEntity;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories.ProductPersistenceRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** JPA adapter that implements {@link ProductRepository} on top of Spring Data. */
@Repository
public class ProductRepositoryImpl implements ProductRepository {
  private final ProductPersistenceRepository repository;

  /** Creates the {@code ProductRepositoryImpl} with the collaborators it depends on. */
  public ProductRepositoryImpl(ProductPersistenceRepository repository) {
    this.repository = repository;
  }

  private Product domain(ProductPersistenceEntity e) {
    return new Product(
        e.getId(),
        e.getExternalId(),
        e.getName(),
        e.getCategory(),
        e.getType(),
        e.getPrice(),
        e.getOldPrice(),
        e.getRating(),
        e.getStock(),
        e.getImageUrl(),
        e.getDescription(),
        e.getTags());
  }

  private ProductPersistenceEntity entity(Product d) {
    var e = new ProductPersistenceEntity();
    e.setId(d.getId());
    e.setExternalId(d.getExternalId());
    e.setName(d.getName());
    e.setCategory(d.getCategory());
    e.setType(d.getType());
    e.setPrice(d.getPrice());
    e.setOldPrice(d.getOldPrice());
    e.setRating(d.getRating());
    e.setStock(d.getStock());
    e.setImageUrl(d.getImageUrl());
    e.setDescription(d.getDescription());
    e.setTags(new ArrayList<>(d.getTags()));
    return e;
  }

  /** Finds all products. */
  @Transactional(readOnly = true)
  public List<Product> findAll() {
    return repository.findAll().stream().map(this::domain).toList();
  }

  /** Finds the product by external id. */
  @Transactional(readOnly = true)
  public Optional<Product> findByExternalId(String id) {
    return repository.findByExternalId(id).map(this::domain);
  }

  /** Saves the given product. */
  @Transactional
  public Product save(Product d) {
    var s = repository.save(entity(d));
    d.setId(s.getId());
    return d;
  }

  /** Checks whether a product exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }

  /** Deletes the given product. */
  @Transactional
  public void delete(Product product) {
    repository.delete(entity(product));
  }
}
