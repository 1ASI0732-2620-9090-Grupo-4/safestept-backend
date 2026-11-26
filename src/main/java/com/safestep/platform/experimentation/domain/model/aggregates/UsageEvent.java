package com.safestep.platform.experimentation.domain.model.aggregates;

import com.safestep.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import java.time.Instant;

/** Aggregate root that models a usage event captured for the experiments. */
public class UsageEvent extends AbstractDomainAggregateRoot<UsageEvent> {
  private Long id;
  private final String eventId;
  private final String name;
  private final String userKey;
  private final String sessionId;
  private final String platform;
  private final String appVersion;
  private final Instant occurredAt;
  private final String properties;
  private final String assignments;

  /** Creates a new {@code UsageEvent}; properties and assignments are JSON documents. */
  public UsageEvent(
      Long id,
      String eventId,
      String name,
      String userKey,
      String sessionId,
      String platform,
      String appVersion,
      Instant occurredAt,
      String properties,
      String assignments) {
    this.id = id;
    this.eventId = eventId;
    this.name = name;
    this.userKey = userKey;
    this.sessionId = sessionId;
    this.platform = platform;
    this.appVersion = appVersion;
    this.occurredAt = occurredAt;
    this.properties = properties;
    this.assignments = assignments;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long v) {
    id = v;
  }

  public String getEventId() {
    return eventId;
  }

  public String getName() {
    return name;
  }

  public String getUserKey() {
    return userKey;
  }

  public String getSessionId() {
    return sessionId;
  }

  public String getPlatform() {
    return platform;
  }

  public String getAppVersion() {
    return appVersion;
  }

  public Instant getOccurredAt() {
    return occurredAt;
  }

  public String getProperties() {
    return properties;
  }

  public String getAssignments() {
    return assignments;
  }
}
