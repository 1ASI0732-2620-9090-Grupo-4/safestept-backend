package com.safestep.platform.iam.domain.model.commands;

import java.util.List;

/** Command to sign up. */
public record SignUpCommand(String username, String password, List<String> roles) {}
