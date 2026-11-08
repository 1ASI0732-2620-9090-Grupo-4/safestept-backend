package com.safestep.platform.commerce.domain.model.valueobjects;

/** Value object that represents the stripe webhook event. */
public record StripeWebhookEvent(String type, String sessionId, String paymentIntentId) {
  public boolean isCheckoutSessionCompleted() {
    return "checkout.session.completed".equals(type);
  }

  public boolean isCheckoutSessionExpired() {
    return "checkout.session.expired".equals(type);
  }
}
