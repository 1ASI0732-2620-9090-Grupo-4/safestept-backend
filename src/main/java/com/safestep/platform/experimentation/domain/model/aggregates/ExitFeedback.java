package com.safestep.platform.experimentation.domain.model.aggregates;

import com.safestep.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import java.time.Instant;

/**
 * Aggregate root that models the optional free text a user writes when leaving a simulation. It is
 * kept apart from the event log and tied only to the pseudonymous user key.
 */
public class ExitFeedback extends AbstractDomainAggregateRoot<ExitFeedback> {
  private Long id;
  private final String userKey;
  private final String reason;
  private final Integer stepIndex;
  private final String freeText;
  private final Instant createdAt;

  /** Creates a new {@code ExitFeedback}. */
  public ExitFeedback(
      Long id,
      String userKey,
      String reason,
      Integer stepIndex,
      String freeText,
      Instant createdAt) {
    this.id = id;
    this.userKey = userKey;
    this.reason = reason;
    this.stepIndex = stepIndex;
    this.freeText = freeText;
    this.createdAt = createdAt;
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

  public String getReason() {
    return reason;
  }

  public Integer getStepIndex() {
    return stepIndex;
  }

  public String getFreeText() {
    return freeText;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
