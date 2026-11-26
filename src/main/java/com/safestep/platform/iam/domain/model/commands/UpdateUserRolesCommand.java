package com.safestep.platform.iam.domain.model.commands;

import java.util.List;

/** Command to update user roles. */
public record UpdateUserRolesCommand(Long userId, List<String> roleNames, String actingUsername) {}
