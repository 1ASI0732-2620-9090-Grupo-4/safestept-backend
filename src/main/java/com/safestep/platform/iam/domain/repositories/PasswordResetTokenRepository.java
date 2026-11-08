package com.safestep.platform.iam.domain.repositories;

import com.safestep.platform.iam.domain.model.aggregates.PasswordResetToken;
import java.util.Optional;

/** Repository contract for the password reset token aggregate. */
public interface PasswordResetTokenRepository {
  /** Finds the password reset token by token hash. */
  Optional<PasswordResetToken> findByTokenHash(String tokenHash);

  /** Saves the given password reset token. */
  PasswordResetToken save(PasswordResetToken passwordResetToken);
}
