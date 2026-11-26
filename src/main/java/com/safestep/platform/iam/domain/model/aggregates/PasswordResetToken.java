package com.safestep.platform.iam.domain.model.aggregates;

import com.safestep.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

/**
 * Aggregate root that models the password reset token of the identity and access (IAM) bounded
 * context.
 */
@Getter
public class PasswordResetToken extends AbstractDomainAggregateRoot<PasswordResetToken> {
  @Setter private Long id;
  private final String tokenHash;
  private final String username;
  private final Instant expiresAt;
  private Instant usedAt;

  /** Creates a new {@code PasswordResetToken} with the given values. */
  public PasswordResetToken(
      Long id, String tokenHash, String username, Instant expiresAt, Instant usedAt) {
    this.id = id;
    this.tokenHash = tokenHash;
    this.username = username;
    this.expiresAt = expiresAt;
    this.usedAt = usedAt;
  }

  /** Checks whether the token has expired at the given instant. */
  public boolean isExpired(Instant now) {
    return !expiresAt.isAfter(now);
  }

  public boolean isUsed() {
    return usedAt != null;
  }

  /** Checks whether the token is unused and has not expired at the given instant. */
  public boolean isActive(Instant now) {
    return !isUsed() && !isExpired(now);
  }

  /** Marks the used. */
  public void markUsed(Instant usedAt) {
    this.usedAt = usedAt;
  }
}
