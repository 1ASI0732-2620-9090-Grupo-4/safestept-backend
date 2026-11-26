package com.safestep.platform.gamification.domain.model.aggregates;

import com.safestep.platform.gamification.domain.model.valueobjects.GamificationValueObjects.BadgeRarity;
import com.safestep.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

/** Aggregate root that models the badge of the gamification bounded context. */
public class Badge extends AbstractDomainAggregateRoot<Badge> {
  private Long id;
  private final String externalId;
  private final String name;
  private final String description;
  private final String unlockRequirement;
  private final BadgeRarity rarity;

  /** Creates a new {@code Badge} with the given values. */
  public Badge(
      Long id,
      String externalId,
      String name,
      BadgeRarity rarity,
      String description,
      String requirement) {
    this.id = id;
    this.externalId = externalId;
    this.name = name;
    this.rarity = rarity;
    this.description = description;
    unlockRequirement = requirement;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long v) {
    id = v;
  }

  public String getExternalId() {
    return externalId;
  }

  public String getName() {
    return name;
  }

  public BadgeRarity getRarity() {
    return rarity;
  }

  public String getDescription() {
    return description;
  }

  public String getUnlockRequirement() {
    return unlockRequirement;
  }
}
