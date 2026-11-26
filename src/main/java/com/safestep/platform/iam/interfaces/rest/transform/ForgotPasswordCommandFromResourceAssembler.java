package com.safestep.platform.iam.interfaces.rest.transform;

import com.safestep.platform.iam.domain.model.commands.ForgotPasswordCommand;
import com.safestep.platform.iam.interfaces.rest.resources.ForgotPasswordResource;

/** Assembler that builds a ForgotPasswordCommand from its REST resource. */
public final class ForgotPasswordCommandFromResourceAssembler {
  private ForgotPasswordCommandFromResourceAssembler() {}

  /** Converts the given forgot password resource into a forgot password command. */
  public static ForgotPasswordCommand toCommandFromResource(ForgotPasswordResource resource) {
    return new ForgotPasswordCommand(resource.username());
  }
}
