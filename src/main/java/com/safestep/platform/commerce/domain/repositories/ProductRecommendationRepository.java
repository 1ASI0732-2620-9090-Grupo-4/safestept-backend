package com.safestep.platform.commerce.domain.repositories;

import com.safestep.platform.commerce.domain.model.valueobjects.ProductRecommendation;
import java.util.List;

/** Repository contract for the product recommendation aggregate. */
public interface ProductRecommendationRepository {
  /** Finds the product recommendations by username. */
  List<ProductRecommendation> findByUsername(String username);

  /** Finds all product recommendations. */
  List<ProductRecommendation> findAll();

  /** Saves the given product recommendation. */
  void save(ProductRecommendation recommendation);

  /** Checks whether a product recommendation exists for the given external id. */
  boolean existsByExternalId(String id);
}
