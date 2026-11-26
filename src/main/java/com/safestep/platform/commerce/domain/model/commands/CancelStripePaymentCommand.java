package com.safestep.platform.commerce.domain.model.commands;

/** Command to cancel stripe payment. */
public record CancelStripePaymentCommand(
    String username, String orderExternalId, String stripeSessionId) {}
