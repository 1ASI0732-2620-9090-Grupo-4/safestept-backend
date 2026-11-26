package com.safestep.platform.commerce.domain.model.commands;

/** Command to update cart item. */
public record UpdateCartItemCommand(String username, String itemId, int quantity) {}
