package com.safestep.platform.iam.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.iam.infrastructure.persistence.jpa.entities.PasswordResetTokenPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the password reset token persistence entity. */
public interface PasswordResetTokenPersistenceRepository
    extends JpaRepository<PasswordResetTokenPersistenceEntity, Long> {
  /** Finds the password reset token persistence entity by token hash. */
  Optional<PasswordResetTokenPersistenceEntity> findByTokenHash(String tokenHash);
}
