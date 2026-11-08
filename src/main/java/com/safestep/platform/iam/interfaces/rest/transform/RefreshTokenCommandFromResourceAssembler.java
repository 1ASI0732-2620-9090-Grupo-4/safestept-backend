package com.safestep.platform.iam.interfaces.rest.transform;

import com.safestep.platform.iam.domain.model.commands.RefreshTokenCommand;
import com.safestep.platform.iam.interfaces.rest.resources.RefreshTokenResource;

/** Assembler that builds a RefreshTokenCommand from its REST resource. */
public final class RefreshTokenCommandFromResourceAssembler {
  private RefreshTokenCommandFromResourceAssembler() {}

  /** Converts the given refresh token resource into a refresh token command. */
  public static RefreshTokenCommand toCommandFromResource(RefreshTokenResource resource) {
    return new RefreshTokenCommand(resource.refreshToken());
  }
}
