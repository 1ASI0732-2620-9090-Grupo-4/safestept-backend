package com.safestep.platform.iam.domain.repositories;

import com.safestep.platform.iam.domain.model.aggregates.RefreshToken;
import java.util.List;
import java.util.Optional;

/** Repository contract for the refresh token aggregate. */
public interface RefreshTokenRepository {
  /** Finds the refresh token by token hash. */
  Optional<RefreshToken> findByTokenHash(String tokenHash);

  /** Finds the active by username. */
  List<RefreshToken> findActiveByUsername(String username);

  /** Saves the given refresh token. */
  RefreshToken save(RefreshToken refreshToken);
}
