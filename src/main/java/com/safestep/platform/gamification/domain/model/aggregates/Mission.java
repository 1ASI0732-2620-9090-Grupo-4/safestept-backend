package com.safestep.platform.gamification.domain.model.aggregates;

import com.safestep.platform.gamification.domain.model.valueobjects.GamificationValueObjects.MissionCadence;
import com.safestep.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

/** Aggregate root that models the mission of the gamification bounded context. */
public class Mission extends AbstractDomainAggregateRoot<Mission> {
  private Long id;
  private final String externalId;
  private final String title;
  private final MissionCadence cadence;
  private final int goal;
  private final int rewardXp;
  private final int rewardCoins;
  private final String status;
  private final String instructions;
  private final String unlockRequirement;

  /** Creates a new {@code Mission} with the given values. */
  public Mission(
      Long id,
      String externalId,
      String title,
      MissionCadence cadence,
      int goal,
      int rewardXp,
      int rewardCoins,
      String status,
      String instructions,
      String unlockRequirement) {
    this.id = id;
    this.externalId = externalId;
    this.title = title;
    this.cadence = cadence;
    this.goal = goal;
    this.rewardXp = rewardXp;
    this.rewardCoins = rewardCoins;
    this.status = status;
    this.instructions = instructions;
    this.unlockRequirement = unlockRequirement;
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

  public String getTitle() {
    return title;
  }

  public MissionCadence getCadence() {
    return cadence;
  }

  public int getGoal() {
    return goal;
  }

  public int getRewardXp() {
    return rewardXp;
  }

  public int getRewardCoins() {
    return rewardCoins;
  }

  public String getStatus() {
    return status;
  }

  public String getInstructions() {
    return instructions;
  }

  public String getUnlockRequirement() {
    return unlockRequirement;
  }
}
