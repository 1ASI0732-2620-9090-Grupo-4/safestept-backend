package com.safestep.platform.iam.domain.model.aggregates;

import com.safestep.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

/**
 * Aggregate root that models the refresh token of the identity and access (IAM) bounded context.
 */
@Getter
public class RefreshToken extends AbstractDomainAggregateRoot<RefreshToken> {
  @Setter private Long id;
  private final String tokenHash;
  private final String username;
  private final Instant expiresAt;
  private Instant revokedAt;

  /** Creates a new {@code RefreshToken} with the given values. */
  public RefreshToken(
      Long id, String tokenHash, String username, Instant expiresAt, Instant revokedAt) {
    this.id = id;
    this.tokenHash = tokenHash;
    this.username = username;
    this.expiresAt = expiresAt;
    this.revokedAt = revokedAt;
  }

  /** Checks whether the token has expired at the given instant. */
  public boolean isExpired(Instant now) {
    return !expiresAt.isAfter(now);
  }

  public boolean isRevoked() {
    return revokedAt != null;
  }

  /** Checks whether the token is not revoked and has not expired at the given instant. */
  public boolean isActive(Instant now) {
    return !isRevoked() && !isExpired(now);
  }

  /** Marks the refresh token as revoked at the given instant. */
  public void revoke(Instant revokedAt) {
    this.revokedAt = revokedAt;
  }
}
