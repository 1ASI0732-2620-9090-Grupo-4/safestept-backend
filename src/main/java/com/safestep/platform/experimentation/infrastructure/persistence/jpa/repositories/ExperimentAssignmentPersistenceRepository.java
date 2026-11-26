package com.safestep.platform.experimentation.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.experimentation.infrastructure.persistence.jpa.entities.ExperimentAssignmentPersistenceEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Spring Data JPA repository for the experiment assignment persistence entity. */
public interface ExperimentAssignmentPersistenceRepository
    extends JpaRepository<ExperimentAssignmentPersistenceEntity, Long> {
  /** Finds the assignment of a user in an experiment. */
  Optional<ExperimentAssignmentPersistenceEntity> findByUserKeyAndExperiment(
      String userKey, String experiment);

  /** Counts the assigned users of an experiment grouped by variant. */
  @Query(
      "select a.variant, count(a) from ExperimentAssignmentPersistenceEntity a "
          + "where a.experiment = :experiment group by a.variant")
  List<Object[]> countGroupedByVariant(String experiment);
}
