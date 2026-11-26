package com.safestep.platform.experimentation.domain.model.aggregates;

import com.safestep.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import java.time.Instant;

/** Aggregate root that records the variant of an experiment given to a pseudonymous user. */
public class ExperimentAssignment extends AbstractDomainAggregateRoot<ExperimentAssignment> {
  private Long id;
  private final String userKey;
  private final String experiment;
  private final String variant;
  private final Instant assignedAt;

  /** Creates a new {@code ExperimentAssignment}. */
  public ExperimentAssignment(
      Long id, String userKey, String experiment, String variant, Instant assignedAt) {
    this.id = id;
    this.userKey = userKey;
    this.experiment = experiment;
    this.variant = variant;
    this.assignedAt = assignedAt;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long v) {
    id = v;
  }

  public String getUserKey() {
    return userKey;
  }

  public String getExperiment() {
    return experiment;
  }

  public String getVariant() {
    return variant;
  }

  public Instant getAssignedAt() {
    return assignedAt;
  }
}
