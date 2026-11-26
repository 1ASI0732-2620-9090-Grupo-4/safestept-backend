package com.safestep.platform.analytics.domain.repositories;

import com.safestep.platform.analytics.domain.model.aggregates.Certificate;
import java.util.List;

/** Repository contract for the certificate aggregate. */
public interface CertificateRepository {
  /** Finds the certificates by username. */
  List<Certificate> findByUsername(String username);

  /** Saves the given certificate. */
  Certificate save(Certificate certificate);

  /** Checks whether a certificate exists for the given verification code. */
  boolean existsByVerificationCode(String code);
}
