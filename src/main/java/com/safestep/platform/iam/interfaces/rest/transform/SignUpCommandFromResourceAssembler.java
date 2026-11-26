package com.safestep.platform.iam.interfaces.rest.transform;

import com.safestep.platform.iam.domain.model.commands.SignUpCommand;
import com.safestep.platform.iam.interfaces.rest.resources.SignUpResource;
import java.util.List;

/** Assembler that builds a SignUpCommand from its REST resource. */
public class SignUpCommandFromResourceAssembler {

  /** Converts the given sign up resource into a sign up command. */
  public static SignUpCommand toCommandFromResource(SignUpResource resource) {
    return new SignUpCommand(resource.username(), resource.password(), List.of("ROLE_USER"));
  }
}
