package com.safestep.platform.commerce.domain.model.valueobjects;

/** Value object that represents the category. */
public record Category(Long id, String externalId, String name, int productCount) {}
