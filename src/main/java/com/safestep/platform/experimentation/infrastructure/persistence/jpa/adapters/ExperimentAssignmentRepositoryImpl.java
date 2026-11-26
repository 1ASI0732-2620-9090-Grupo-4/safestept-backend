package com.safestep.platform.experimentation.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.safestep.platform.experimentation.domain.repositories.ExperimentAssignmentRepository;
import com.safestep.platform.experimentation.infrastructure.persistence.jpa.entities.ExperimentAssignmentPersistenceEntity;
import com.safestep.platform.experimentation.infrastructure.persistence.jpa.repositories.ExperimentAssignmentPersistenceRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link ExperimentAssignmentRepository} on top of Spring Data. */
@Repository
public class ExperimentAssignmentRepositoryImpl implements ExperimentAssignmentRepository {
  private final ExperimentAssignmentPersistenceRepository repository;

  /** Creates the {@code ExperimentAssignmentRepositoryImpl} with its collaborators. */
  public ExperimentAssignmentRepositoryImpl(ExperimentAssignmentPersistenceRepository repository) {
    this.repository = repository;
  }

  /** Finds the assignment of a user in an experiment. */
  @Override
  public Optional<ExperimentAssignment> findByUserKeyAndExperiment(
      String userKey, String experiment) {
    return repository
        .findByUserKeyAndExperiment(userKey, experiment)
        .map(
            e ->
                new ExperimentAssignment(
                    e.getId(), e.getUserKey(), e.getExperiment(), e.getVariant(),
                    e.getAssignedAt()));
  }

  /** Saves the given assignment. */
  @Override
  public ExperimentAssignment save(ExperimentAssignment assignment) {
    var entity = new ExperimentAssignmentPersistenceEntity();
    entity.setUserKey(assignment.getUserKey());
    entity.setExperiment(assignment.getExperiment());
    entity.setVariant(assignment.getVariant());
    entity.setAssignedAt(assignment.getAssignedAt());
    assignment.setId(repository.save(entity).getId());
    return assignment;
  }

  /** Counts the users assigned to each variant of an experiment. */
  @Override
  public Map<String, Long> countByVariant(String experiment) {
    Map<String, Long> counts = new LinkedHashMap<>();
    for (Object[] row : repository.countGroupedByVariant(experiment)) {
      counts.put((String) row[0], ((Number) row[1]).longValue());
    }
    return counts;
  }
}
