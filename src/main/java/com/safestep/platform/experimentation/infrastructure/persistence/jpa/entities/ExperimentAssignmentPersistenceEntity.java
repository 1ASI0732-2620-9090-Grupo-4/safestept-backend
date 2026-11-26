package com.safestep.platform.experimentation.infrastructure.persistence.jpa.entities;

import com.safestep.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

/** JPA entity that stores the variant of an experiment given to a pseudonymous user. */
@Entity
@Table(
    name = "experiment_assignments",
    uniqueConstraints = @UniqueConstraint(columnNames = {"userKey", "experiment"}))
public class ExperimentAssignmentPersistenceEntity extends AuditableAbstractPersistenceEntity {
  @Column(nullable = false)
  private String userKey;

  @Column(nullable = false)
  private String experiment;

  @Column(nullable = false)
  private String variant;

  @Column(nullable = false)
  private Instant assignedAt;

  public String getUserKey() {
    return userKey;
  }

  public void setUserKey(String v) {
    userKey = v;
  }

  public String getExperiment() {
    return experiment;
  }

  public void setExperiment(String v) {
    experiment = v;
  }

  public String getVariant() {
    return variant;
  }

  public void setVariant(String v) {
    variant = v;
  }

  public Instant getAssignedAt() {
    return assignedAt;
  }

  public void setAssignedAt(Instant v) {
    assignedAt = v;
  }
}
