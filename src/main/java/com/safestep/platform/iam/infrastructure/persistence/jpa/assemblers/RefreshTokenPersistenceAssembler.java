package com.safestep.platform.iam.infrastructure.persistence.jpa.assemblers;

import com.safestep.platform.iam.domain.model.aggregates.RefreshToken;
import com.safestep.platform.iam.infrastructure.persistence.jpa.entities.RefreshTokenPersistenceEntity;

/** Assembler that maps refresh token domain objects to and from their persistence entities. */
public final class RefreshTokenPersistenceAssembler {
  private RefreshTokenPersistenceAssembler() {}

  /** Converts the given refresh token persistence entity into a refresh token. */
  public static RefreshToken toDomainFromPersistence(RefreshTokenPersistenceEntity entity) {
    return new RefreshToken(
        entity.getId(),
        entity.getTokenHash(),
        entity.getUsername(),
        entity.getExpiresAt(),
        entity.getRevokedAt());
  }

  /** Converts the given refresh token into a refresh token persistence entity. */
  public static RefreshTokenPersistenceEntity toPersistenceFromDomain(RefreshToken token) {
    var entity = new RefreshTokenPersistenceEntity();
    if (token.getId() != null) {
      entity.setId(token.getId());
    }
    entity.setTokenHash(token.getTokenHash());
    entity.setUsername(token.getUsername());
    entity.setExpiresAt(token.getExpiresAt());
    entity.setRevokedAt(token.getRevokedAt());
    return entity;
  }
}
