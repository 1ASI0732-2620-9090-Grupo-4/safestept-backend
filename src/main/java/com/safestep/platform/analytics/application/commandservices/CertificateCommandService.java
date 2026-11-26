package com.safestep.platform.analytics.application.commandservices;

import com.safestep.platform.analytics.domain.model.aggregates.Certificate;
import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;

/** Command service of the analytics bounded context for certificate operations. */
public interface CertificateCommandService {
  /** Issues a certificate to the user for a simulation attempt that reached the minimum score. */
  Result<Certificate, ApplicationError> issue(
      String username, String simulationSlug, String simulationTitle, int score);
}
