package com.safestep.platform.experimentation.domain.model.commands;

/**
 * Command to obtain, and record when new, the variants of the active experiments of a user.
 *
 * @param username user whose variants are requested
 * @param eligible whether the user can take part in experiments; administrators and other
 *     excluded accounts receive the standard experience and are not recorded
 */
public record AssignExperimentsCommand(String username, boolean eligible) {}
