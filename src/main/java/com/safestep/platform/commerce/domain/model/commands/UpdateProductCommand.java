package com.safestep.platform.commerce.domain.model.commands;

import com.safestep.platform.commerce.domain.model.aggregates.Product;

/** Command to update product. */
public record UpdateProductCommand(String productId, Product product) {}
