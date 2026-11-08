package com.safestep.platform.commerce.interfaces.rest.resources;

/** REST resource for stripe checkout session. */
public record StripeCheckoutSessionResource(String sessionUrl, String sessionId) {}
