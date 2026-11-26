package com.safestep.platform.iam.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.iam.infrastructure.persistence.jpa.entities.RefreshTokenPersistenceEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the refresh token persistence entity. */
public interface RefreshTokenPersistenceRepository
    extends JpaRepository<RefreshTokenPersistenceEntity, Long> {
  /** Finds the refresh token persistence entity by token hash. */
  Optional<RefreshTokenPersistenceEntity> findByTokenHash(String tokenHash);

  /** Finds the refresh token persistence entities by username and revoked at is null. */
  List<RefreshTokenPersistenceEntity> findByUsernameAndRevokedAtIsNull(String username);
}
