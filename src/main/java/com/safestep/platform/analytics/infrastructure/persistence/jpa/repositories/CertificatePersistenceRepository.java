package com.safestep.platform.analytics.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.analytics.infrastructure.persistence.jpa.entities.CertificatePersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the certificate persistence entity. */
public interface CertificatePersistenceRepository
    extends JpaRepository<CertificatePersistenceEntity, Long> {
  /** Finds the certificate persistence entities by username. */
  List<CertificatePersistenceEntity> findByUsernameOrderByIssuedAtDesc(String username);

  /** Checks whether a certificate exists for the given verification code. */
  boolean existsByVerificationCode(String code);
}
