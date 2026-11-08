package com.safestep.platform.commerce.domain.repositories;

import com.safestep.platform.commerce.domain.model.aggregates.Order;
import java.util.List;
import java.util.Optional;

/** Repository contract for the order aggregate. */
public interface OrderRepository {
  /** Finds the orders by username. */
  List<Order> findByUsername(String username);

  /** Finds the order by external id. */
  Optional<Order> findByExternalId(String externalId);

  /** Finds the order by stripe checkout session id. */
  Optional<Order> findByStripeCheckoutSessionId(String sessionId);

  /** Saves the given order. */
  Order save(Order order);

  /** Checks whether a order exists for the given external id. */
  boolean existsByExternalId(String id);
}
