package com.safestep.platform.iam.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.iam.infrastructure.persistence.jpa.entities.PasswordResetTokenPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenPersistenceRepository
    extends JpaRepository<PasswordResetTokenPersistenceEntity, Long> {
  Optional<PasswordResetTokenPersistenceEntity> findByTokenHash(String tokenHash);
}
