package com.safestep.platform.commerce.domain.repositories;

import com.safestep.platform.commerce.domain.model.aggregates.Product;
import java.util.List;
import java.util.Optional;

/** Repository contract for the product aggregate. */
public interface ProductRepository {
  /** Finds all products. */
  List<Product> findAll();

  /** Finds the product by external id. */
  Optional<Product> findByExternalId(String id);

  /** Saves the given product. */
  Product save(Product p);

  /** Checks whether a product exists for the given external id. */
  boolean existsByExternalId(String id);

  /** Deletes the given product. */
  void delete(Product product);
}
