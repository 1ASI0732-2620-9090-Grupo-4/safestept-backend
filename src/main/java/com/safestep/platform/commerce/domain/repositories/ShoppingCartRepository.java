package com.safestep.platform.commerce.domain.repositories;

import com.safestep.platform.commerce.domain.model.entities.CartItem;
import java.util.List;
import java.util.Optional;

/** Repository contract for the shopping cart aggregate. */
public interface ShoppingCartRepository {
  /** Finds the cart items by username. */
  List<CartItem> findByUsername(String username);

  /** Finds the cart item by external id and username. */
  Optional<CartItem> findByExternalIdAndUsername(String id, String username);

  /** Saves the given cart item. */
  CartItem save(CartItem item);

  /** Deletes the given cart item. */
  void delete(CartItem item);

  /** Deletes the shopping carts matching the given username. */
  void deleteByUsername(String username);

  /** Checks whether a shopping cart exists for the given external id. */
  boolean existsByExternalId(String id);
}
