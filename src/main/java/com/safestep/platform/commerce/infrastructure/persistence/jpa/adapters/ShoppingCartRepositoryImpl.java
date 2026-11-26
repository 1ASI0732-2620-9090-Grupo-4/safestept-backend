package com.safestep.platform.commerce.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.commerce.domain.model.entities.CartItem;
import com.safestep.platform.commerce.domain.repositories.ShoppingCartRepository;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.CartItemPersistenceEntity;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories.CartItemPersistenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link ShoppingCartRepository} on top of Spring Data. */
@Repository
public class ShoppingCartRepositoryImpl implements ShoppingCartRepository {
  private final CartItemPersistenceRepository repository;

  /** Creates the {@code ShoppingCartRepositoryImpl} with the collaborators it depends on. */
  public ShoppingCartRepositoryImpl(CartItemPersistenceRepository repository) {
    this.repository = repository;
  }

  private CartItem domain(CartItemPersistenceEntity e) {
    return new CartItem(
        e.getId(),
        e.getExternalId(),
        e.getUsername(),
        e.getProductId(),
        e.getQuantity(),
        e.getAddedAt());
  }

  private CartItemPersistenceEntity entity(CartItem d) {
    var e = new CartItemPersistenceEntity();
    e.setId(d.getId());
    e.setExternalId(d.getExternalId());
    e.setUsername(d.getUsername());
    e.setProductId(d.getProductId());
    e.setQuantity(d.getQuantity());
    e.setAddedAt(d.getAddedAt());
    return e;
  }

  /** Finds the cart items by username. */
  public List<CartItem> findByUsername(String u) {
    return repository.findByUsername(u).stream().map(this::domain).toList();
  }

  /** Finds the cart item by external id and username. */
  public Optional<CartItem> findByExternalIdAndUsername(String id, String u) {
    return repository.findByExternalIdAndUsername(id, u).map(this::domain);
  }

  /** Saves the given cart item. */
  public CartItem save(CartItem d) {
    var s = repository.save(entity(d));
    d.setId(s.getId());
    return d;
  }

  /** Deletes the given cart item. */
  public void delete(CartItem d) {
    repository.delete(entity(d));
  }

  /** Deletes the shopping carts matching the given username. */
  public void deleteByUsername(String u) {
    repository.deleteByUsername(u);
  }

  /** Checks whether a shopping cart exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }
}
