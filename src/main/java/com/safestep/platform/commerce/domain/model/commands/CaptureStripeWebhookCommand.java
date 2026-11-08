package com.safestep.platform.commerce.domain.model.commands;

/** Command to capture stripe webhook. */
public record CaptureStripeWebhookCommand(String payload, String signature) {}
