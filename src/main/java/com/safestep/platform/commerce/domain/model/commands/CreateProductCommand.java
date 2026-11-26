package com.safestep.platform.commerce.domain.model.commands;

import com.safestep.platform.commerce.domain.model.aggregates.Product;

/** Command to create product. */
public record CreateProductCommand(Product product) {}
