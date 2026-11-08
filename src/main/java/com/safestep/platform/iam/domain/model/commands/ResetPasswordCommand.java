package com.safestep.platform.iam.domain.model.commands;

/** Command to reset password. */
public record ResetPasswordCommand(String resetToken, String newPassword) {}
