package com.safestep.platform.iam.interfaces.rest.transform;

import com.safestep.platform.iam.domain.model.commands.UpdateUserRolesCommand;
import com.safestep.platform.iam.interfaces.rest.resources.UpdateUserRolesResource;

/** Assembler that builds a UpdateUserRolesCommand from its REST resource. */
public final class UpdateUserRolesCommandFromResourceAssembler {
  private UpdateUserRolesCommandFromResourceAssembler() {}

  /** Converts the given long into a update user roles command. */
  public static UpdateUserRolesCommand toCommandFromResource(
      Long userId, String actingUsername, UpdateUserRolesResource resource) {
    return new UpdateUserRolesCommand(userId, resource.roles(), actingUsername);
  }
}
