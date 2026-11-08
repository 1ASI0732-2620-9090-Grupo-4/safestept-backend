package com.safestep.platform.iam.interfaces.rest.transform;

import com.safestep.platform.iam.domain.model.commands.LogoutCommand;
import com.safestep.platform.iam.interfaces.rest.resources.LogoutResource;

/** Assembler that builds a LogoutCommand from its REST resource. */
public final class LogoutCommandFromResourceAssembler {
  private LogoutCommandFromResourceAssembler() {}

  /** Converts the given logout resource into a logout command. */
  public static LogoutCommand toCommandFromResource(LogoutResource resource) {
    return new LogoutCommand(resource.refreshToken());
  }
}
