package com.safestep.platform.commerce.domain.model.valueobjects;

/** Value object that represents the stripe checkout session. */
public record StripeCheckoutSession(String sessionId, String sessionUrl) {}
