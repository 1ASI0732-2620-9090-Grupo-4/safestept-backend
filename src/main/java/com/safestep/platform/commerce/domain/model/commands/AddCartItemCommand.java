package com.safestep.platform.commerce.domain.model.commands;

/** Command to add cart item. */
public record AddCartItemCommand(String username, String productId, int quantity) {}
