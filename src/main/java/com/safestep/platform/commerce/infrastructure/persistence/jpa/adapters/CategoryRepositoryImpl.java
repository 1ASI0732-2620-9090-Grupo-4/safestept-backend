package com.safestep.platform.commerce.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.commerce.domain.model.valueobjects.Category;
import com.safestep.platform.commerce.domain.repositories.CategoryRepository;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.CategoryPersistenceEntity;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories.CategoryPersistenceRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link CategoryRepository} on top of Spring Data. */
@Repository
public class CategoryRepositoryImpl implements CategoryRepository {
  private final CategoryPersistenceRepository repository;

  /** Creates the {@code CategoryRepositoryImpl} with the collaborators it depends on. */
  public CategoryRepositoryImpl(CategoryPersistenceRepository repository) {
    this.repository = repository;
  }

  /** Finds all categories. */
  public List<Category> findAll() {
    return repository.findAll().stream()
        .map(e -> new Category(e.getId(), e.getExternalId(), e.getName(), e.getProductCount()))
        .toList();
  }

  /** Saves the given category. */
  public void save(Category v) {
    var e = new CategoryPersistenceEntity();
    e.setExternalId(v.externalId());
    e.setName(v.name());
    e.setProductCount(v.productCount());
    repository.save(e);
  }

  /** Checks whether a category exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }
}
