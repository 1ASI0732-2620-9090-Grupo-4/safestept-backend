package com.safestep.platform.commerce.application.internal.outboundservices.stripe;

import com.safestep.platform.commerce.domain.model.valueobjects.StripeWebhookEvent;
import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;

/** Outbound port of the commerce bounded context for stripe webhook verifier. */
public interface StripeWebhookVerifier {
  /** Verifies the signature of a Stripe webhook payload and parses the event it carries. */
  Result<StripeWebhookEvent, ApplicationError> verify(String payload, String signature);
}
