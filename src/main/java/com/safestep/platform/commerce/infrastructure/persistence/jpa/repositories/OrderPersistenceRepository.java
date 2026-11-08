package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.OrderPersistenceEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the order persistence entity. */
public interface OrderPersistenceRepository extends JpaRepository<OrderPersistenceEntity, Long> {
  /** Finds the order persistence entities by username. */
  List<OrderPersistenceEntity> findByUsernameOrderByOrderedAtDesc(String u);

  /** Finds the order persistence entity by external id. */
  Optional<OrderPersistenceEntity> findByExternalId(String id);

  /** Finds the order persistence entity by stripe checkout session id. */
  Optional<OrderPersistenceEntity> findByStripeCheckoutSessionId(String sessionId);

  /** Checks whether a order exists for the given external id. */
  boolean existsByExternalId(String id);
}
