package com.safestep.platform.experimentation.domain.repositories;

import com.safestep.platform.experimentation.domain.model.aggregates.ExperimentAssignment;
import java.util.Map;
import java.util.Optional;

/** Repository contract for the experiment assignment aggregate. */
public interface ExperimentAssignmentRepository {
  /** Finds the assignment of a user in an experiment. */
  Optional<ExperimentAssignment> findByUserKeyAndExperiment(String userKey, String experiment);

  /** Saves the given assignment. */
  ExperimentAssignment save(ExperimentAssignment assignment);

  /** Counts the users assigned to each variant of an experiment. */
  Map<String, Long> countByVariant(String experiment);
}
