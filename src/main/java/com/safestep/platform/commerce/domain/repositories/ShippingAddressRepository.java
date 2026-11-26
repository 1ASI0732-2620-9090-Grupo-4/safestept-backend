package com.safestep.platform.commerce.domain.repositories;

import com.safestep.platform.commerce.domain.model.aggregates.ShippingAddress;
import java.util.List;

/** Repository contract for the shipping address aggregate. */
public interface ShippingAddressRepository {
  /** Finds the shipping addresses by username. */
  List<ShippingAddress> findByUsername(String username);

  /** Saves the given shipping address. */
  void save(ShippingAddress address);

  /** Checks whether a shipping address exists for the given external id. */
  boolean existsByExternalId(String id);
}
