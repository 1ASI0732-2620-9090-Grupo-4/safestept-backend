package com.safestep.platform.iam.domain.model.commands;

/** Command to update user status. */
public record UpdateUserStatusCommand(
    Long userId,
    boolean enabled,
    boolean accountNonLocked,
    boolean accountNonExpired,
    boolean credentialsNonExpired) {}
