package com.safestep.platform.commerce.application.internal.outboundservices.stripe;

import com.safestep.platform.commerce.domain.model.aggregates.Order;
import com.safestep.platform.commerce.domain.model.valueobjects.StripeCheckoutSession;
import com.safestep.platform.commerce.domain.model.valueobjects.StripePaymentConfirmation;
import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;

/** Outbound port of the commerce bounded context for stripe checkout client. */
public interface StripeCheckoutClient {
  /** Creates the checkout session. */
  Result<StripeCheckoutSession, ApplicationError> createCheckoutSession(Order order);

  /** Retrieves the checkout session. */
  Result<StripePaymentConfirmation, ApplicationError> retrieveCheckoutSession(String sessionId);
}
