package com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.PaymentMethodPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the payment method persistence entity. */
public interface PaymentMethodPersistenceRepository
    extends JpaRepository<PaymentMethodPersistenceEntity, Long> {
  /** Checks whether a payment method exists for the given external id. */
  boolean existsByExternalId(String id);
}
