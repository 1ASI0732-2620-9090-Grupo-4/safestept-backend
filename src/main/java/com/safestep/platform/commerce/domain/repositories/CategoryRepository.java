package com.safestep.platform.commerce.domain.repositories;

import com.safestep.platform.commerce.domain.model.valueobjects.Category;
import java.util.List;

/** Repository contract for the category aggregate. */
public interface CategoryRepository {
  /** Finds all categories. */
  List<Category> findAll();

  /** Saves the given category. */
  void save(Category category);

  /** Checks whether a category exists for the given external id. */
  boolean existsByExternalId(String id);
}
