package com.safestep.platform.commerce.domain.repositories;

import com.safestep.platform.commerce.domain.model.valueobjects.PaymentMethod;
import java.util.List;

/** Repository contract for the payment method aggregate. */
public interface PaymentMethodRepository {
  /** Finds all payment methods. */
  List<PaymentMethod> findAll();

  /** Saves the given payment method. */
  void save(PaymentMethod method);

  /** Checks whether a payment method exists for the given external id. */
  boolean existsByExternalId(String id);
}
