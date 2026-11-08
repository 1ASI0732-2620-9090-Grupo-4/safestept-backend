package com.safestep.platform.iam.interfaces.rest.transform;

import com.safestep.platform.iam.domain.model.commands.ResetPasswordCommand;
import com.safestep.platform.iam.interfaces.rest.resources.ResetPasswordResource;

/** Assembler that builds a ResetPasswordCommand from its REST resource. */
public final class ResetPasswordCommandFromResourceAssembler {
  private ResetPasswordCommandFromResourceAssembler() {}

  /** Converts the given reset password resource into a reset password command. */
  public static ResetPasswordCommand toCommandFromResource(ResetPasswordResource resource) {
    return new ResetPasswordCommand(resource.resetToken(), resource.newPassword());
  }
}
