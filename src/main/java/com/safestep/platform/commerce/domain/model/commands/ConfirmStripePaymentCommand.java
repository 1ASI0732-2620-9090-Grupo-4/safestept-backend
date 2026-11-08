package com.safestep.platform.commerce.domain.model.commands;

/** Command to confirm stripe payment. */
public record ConfirmStripePaymentCommand(
    String username, String orderExternalId, String stripeSessionId) {}
