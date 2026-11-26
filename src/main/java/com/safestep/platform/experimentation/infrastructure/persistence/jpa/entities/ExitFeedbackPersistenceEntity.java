package com.safestep.platform.experimentation.infrastructure.persistence.jpa.entities;

import com.safestep.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;

/** JPA entity that stores the optional free text of the exit survey. */
@Entity
@Table(name = "exit_feedbacks")
public class ExitFeedbackPersistenceEntity extends AuditableAbstractPersistenceEntity {
  @Column(nullable = false)
  private String userKey;

  @Column(nullable = false)
  private String reason;

  private Integer stepIndex;

  @Column(length = 500)
  private String freeText;

  @Column(nullable = false)
  private Instant submittedAt;

  public String getUserKey() {
    return userKey;
  }

  public void setUserKey(String v) {
    userKey = v;
  }

  public String getReason() {
    return reason;
  }

  public void setReason(String v) {
    reason = v;
  }

  public Integer getStepIndex() {
    return stepIndex;
  }

  public void setStepIndex(Integer v) {
    stepIndex = v;
  }

  public String getFreeText() {
    return freeText;
  }

  public void setFreeText(String v) {
    freeText = v;
  }

  public Instant getSubmittedAt() {
    return submittedAt;
  }

  public void setSubmittedAt(Instant v) {
    submittedAt = v;
  }
}
