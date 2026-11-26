package com.safestep.platform.gamification.domain.model.aggregates;

import com.safestep.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import java.time.Instant;

/** Aggregate root that models the coin transaction of the gamification bounded context. */
public class CoinTransaction extends AbstractDomainAggregateRoot<CoinTransaction> {
  private Long id;
  private final String externalId;
  private final String username;
  private final String simulationId;
  private final String simulationTitle;
  private final int baseCoins;
  private final int earnedCoins;
  private final int score;
  private final double multiplier;
  private final double accuracy;
  private final Instant createdAt;

  /** Creates a new {@code CoinTransaction} with the given values. */
  public CoinTransaction(
      Long id,
      String externalId,
      String username,
      String simulationId,
      String title,
      int base,
      int earned,
      int score,
      double multiplier,
      double accuracy,
      Instant at) {
    this.id = id;
    this.externalId = externalId;
    this.username = username;
    this.simulationId = simulationId;
    simulationTitle = title;
    baseCoins = base;
    earnedCoins = earned;
    this.score = score;
    this.multiplier = multiplier;
    this.accuracy = accuracy;
    createdAt = at;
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

  public String getUsername() {
    return username;
  }

  public String getSimulationId() {
    return simulationId;
  }

  public String getSimulationTitle() {
    return simulationTitle;
  }

  public int getBaseCoins() {
    return baseCoins;
  }

  public int getEarnedCoins() {
    return earnedCoins;
  }

  public int getScore() {
    return score;
  }

  public double getMultiplier() {
    return multiplier;
  }

  public double getAccuracy() {
    return accuracy;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
