package com.safestep.platform.simulation.domain.model.entities;

/** Immutable attempt error owned by an aggregate of the medical simulation bounded context. */
public record AttemptError(int stepNumber, String description, String severity) {}
