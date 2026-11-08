package com.safestep.platform.commerce.domain.model.commands;

/** Command to create stripe checkout session. */
public record CreateStripeCheckoutSessionCommand(String username, String orderExternalId) {}
