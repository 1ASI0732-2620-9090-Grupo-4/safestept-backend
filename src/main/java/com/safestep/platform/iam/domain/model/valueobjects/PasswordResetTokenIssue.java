package com.safestep.platform.iam.domain.model.valueobjects;

import java.time.Instant;

/** Value object that represents the password reset token issue. */
public record PasswordResetTokenIssue(String username, String resetToken, Instant expiresAt) {}
