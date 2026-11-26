package com.safestep.platform.experimentation.interfaces.acl;

/**
 * Facade that exposes the experimentation bounded context to other contexts, so that a feature can
 * ask which variant of an experiment a user must see without knowing how it is assigned.
 */
public interface ExperimentationContextFacade {
  /**
   * Returns the variant of the experiment for the given user, or the standard variant when the
   * experiment is not running or the user is excluded.
   */
  String variantFor(String username, boolean eligible, String experiment);
}
