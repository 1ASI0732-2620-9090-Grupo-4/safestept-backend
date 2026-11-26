package com.safestep.platform.experimentation.infrastructure.persistence.jpa.entities;

import com.safestep.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;

/** JPA entity that stores a usage event captured for the experiments. */
@Entity
@Table(
    name = "usage_events",
    indexes = {
      @Index(name = "idx_usage_events_user_name", columnList = "userKey,name"),
      @Index(name = "idx_usage_events_occurred_at", columnList = "occurredAt")
    })
public class UsageEventPersistenceEntity extends AuditableAbstractPersistenceEntity {
  @Column(nullable = false, unique = true)
  private String eventId;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String userKey;

  @Column(nullable = false)
  private String sessionId;

  @Column(nullable = false)
  private String platform;

  private String appVersion;

  @Column(nullable = false)
  private Instant occurredAt;

  @Column(length = 4000)
  private String properties;

  @Column(length = 1000)
  private String assignments;

  public String getEventId() {
    return eventId;
  }

  public void setEventId(String v) {
    eventId = v;
  }

  public String getName() {
    return name;
  }

  public void setName(String v) {
    name = v;
  }

  public String getUserKey() {
    return userKey;
  }

  public void setUserKey(String v) {
    userKey = v;
  }

  public String getSessionId() {
    return sessionId;
  }

  public void setSessionId(String v) {
    sessionId = v;
  }

  public String getPlatform() {
    return platform;
  }

  public void setPlatform(String v) {
    platform = v;
  }

  public String getAppVersion() {
    return appVersion;
  }

  public void setAppVersion(String v) {
    appVersion = v;
  }

  public Instant getOccurredAt() {
    return occurredAt;
  }

  public void setOccurredAt(Instant v) {
    occurredAt = v;
  }

  public String getProperties() {
    return properties;
  }

  public void setProperties(String v) {
    properties = v;
  }

  public String getAssignments() {
    return assignments;
  }

  public void setAssignments(String v) {
    assignments = v;
  }
}
