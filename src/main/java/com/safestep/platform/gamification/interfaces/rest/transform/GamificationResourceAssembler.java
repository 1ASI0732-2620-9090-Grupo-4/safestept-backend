package com.safestep.platform.gamification.interfaces.rest.transform;

import com.safestep.platform.gamification.domain.model.aggregates.Badge;
import com.safestep.platform.gamification.domain.model.aggregates.CoinTransaction;
import com.safestep.platform.gamification.domain.model.aggregates.Mission;
import com.safestep.platform.gamification.domain.model.aggregates.PlayerProgress;
import com.safestep.platform.gamification.domain.model.valueobjects.GamificationValueObjects.BadgeRarity;
import com.safestep.platform.gamification.domain.model.valueobjects.GamificationValueObjects.MissionCadence;
import com.safestep.platform.gamification.domain.model.valueobjects.RewardPolicy;
import com.safestep.platform.gamification.interfaces.rest.resources.BadgeResource;
import com.safestep.platform.gamification.interfaces.rest.resources.CoinTransactionResource;
import com.safestep.platform.gamification.interfaces.rest.resources.LeaderboardResource;
import com.safestep.platform.gamification.interfaces.rest.resources.MissionResource;
import com.safestep.platform.gamification.interfaces.rest.resources.SummaryResource;

/** Assembler that converts gamification domain objects to REST resources and back. */
public final class GamificationResourceAssembler {
  private GamificationResourceAssembler() {}

  /** Converts the given player progress into a summary resource. */
  public static SummaryResource toResource(PlayerProgress p) {
    return new SummaryResource(
        p.getUsername(),
        p.getLevel(),
        p.getXp(),
        p.getSafeCoins(),
        p.getStreakDays(),
        p.getCompletedSimulations());
  }

  /** Converts the given mission into a mission resource. */
  public static MissionResource toResource(Mission m, int progress) {
    return new MissionResource(
        m.getExternalId(),
        m.getTitle(),
        m.getCadence().name(),
        progress,
        m.getGoal(),
        m.getRewardXp(),
        m.getRewardCoins(),
        m.getStatus(),
        m.getInstructions(),
        m.getUnlockRequirement());
  }

  /** Converts the given badge into a badge resource. */
  public static BadgeResource toResource(Badge b, boolean unlocked) {
    return new BadgeResource(
        b.getExternalId(),
        b.getName(),
        b.getRarity().name(),
        unlocked,
        b.getDescription(),
        b.getUnlockRequirement());
  }

  /** Converts the given player progress into a leaderboard resource. */
  public static LeaderboardResource toResource(PlayerProgress p, int rank) {
    return new LeaderboardResource(rank, p.getUsername(), p.getXp(), p.getStreakDays());
  }

  /** Converts the given coin transaction into a coin transaction resource. */
  public static CoinTransactionResource toResource(CoinTransaction t) {
    return new CoinTransactionResource(
        t.getExternalId(),
        t.getUsername(),
        t.getSimulationId(),
        t.getSimulationTitle(),
        t.getBaseCoins(),
        t.getMultiplier(),
        t.getAccuracy(),
        t.getEarnedCoins(),
        RewardPolicy.isSuccessful(t.getAccuracy()),
        t.getCreatedAt());
  }

  /** Converts the given mission resource into a mission. */
  public static Mission toMission(MissionResource r) {
    return new Mission(
        null,
        r.id(),
        r.title(),
        MissionCadence.from(r.cadence()),
        r.goal(),
        r.rewardXp(),
        r.rewardCoins(),
        r.status(),
        r.instructions(),
        r.unlockRequirement());
  }

  /** Converts the given badge resource into a badge. */
  public static Badge toBadge(BadgeResource r) {
    return new Badge(
        null,
        r.id(),
        r.name(),
        BadgeRarity.from(r.rarity()),
        r.description(),
        r.unlockRequirement());
  }
}
