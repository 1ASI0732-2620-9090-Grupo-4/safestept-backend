package com.safestep.platform.iam.interfaces.rest.transform;

import com.safestep.platform.iam.domain.model.commands.UpdateUserStatusCommand;
import com.safestep.platform.iam.interfaces.rest.resources.UpdateUserStatusResource;

/** Assembler that builds a UpdateUserStatusCommand from its REST resource. */
public final class UpdateUserStatusCommandFromResourceAssembler {
  private UpdateUserStatusCommandFromResourceAssembler() {}

  /** Converts the given long into a update user status command. */
  public static UpdateUserStatusCommand toCommandFromResource(
      Long userId, UpdateUserStatusResource resource) {
    return new UpdateUserStatusCommand(
        userId,
        resource.enabled(),
        resource.accountNonLocked(),
        resource.accountNonExpired(),
        resource.credentialsNonExpired());
  }
}
