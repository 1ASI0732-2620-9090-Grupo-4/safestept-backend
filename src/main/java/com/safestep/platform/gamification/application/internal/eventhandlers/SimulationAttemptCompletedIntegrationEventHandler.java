package com.safestep.platform.gamification.application.internal.eventhandlers;

import com.safestep.platform.gamification.domain.model.aggregates.CoinTransaction;
import com.safestep.platform.gamification.domain.model.aggregates.PlayerProgress;
import com.safestep.platform.gamification.domain.model.valueobjects.RewardPolicy;
import com.safestep.platform.gamification.domain.repositories.BadgeRepository;
import com.safestep.platform.gamification.domain.repositories.CoinTransactionRepository;
import com.safestep.platform.gamification.domain.repositories.MissionRepository;
import com.safestep.platform.gamification.domain.repositories.PlayerAchievementRepository;
import com.safestep.platform.gamification.domain.repositories.PlayerProgressRepository;
import com.safestep.platform.simulation.interfaces.events.SimulationAttemptCompletedIntegrationEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Event handler of the gamification bounded context: simulation attempt completed integration
 * event.
 */
@Component
public class SimulationAttemptCompletedIntegrationEventHandler {
  private final PlayerProgressRepository progress;
  private final CoinTransactionRepository transactions;
  private final PlayerAchievementRepository achievements;
  private final MissionRepository missions;
  private final BadgeRepository badges;

  /**
   * Creates the {@code SimulationAttemptCompletedIntegrationEventHandler} with the collaborators it
   * depends on.
   */
  public SimulationAttemptCompletedIntegrationEventHandler(
      PlayerProgressRepository p,
      CoinTransactionRepository t,
      PlayerAchievementRepository a,
      MissionRepository m,
      BadgeRepository b) {
    progress = p;
    transactions = t;
    achievements = a;
    missions = m;
    badges = b;
  }

  /** Handles the simulation attempt completed integration event. */
  @EventListener
  @Transactional
  public void on(SimulationAttemptCompletedIntegrationEvent event) {
    String transactionId = "attempt-" + event.attemptId();
    if (transactions.existsByExternalId(transactionId)) {
      return;
    }
    var player =
        progress
            .findByUsername(event.username())
            .orElseGet(() -> new PlayerProgress(null, event.username(), 1, 0, 0, 0, 0, null));
    long earlierSuccessfulAttempts =
        transactions.findByUsername(event.username()).stream()
            .filter(t -> event.simulationSlug().equals(t.getSimulationId()))
            .filter(t -> RewardPolicy.isSuccessful(t.getAccuracy()))
            .count();
    var reward =
        RewardPolicy.calculate(
            event.coinReward(), event.xpReward(), event.accuracy(), earlierSuccessfulAttempts);
    player.reward(reward.xp(), reward.coins());
    progress.save(player);
    transactions.save(
        new CoinTransaction(
            null,
            transactionId,
            event.username(),
            event.simulationSlug(),
            event.simulationTitle(),
            event.coinReward(),
            reward.coins(),
            event.score(),
            reward.multiplier(),
            event.accuracy(),
            event.occurredOn()));
    missions.findAll().stream()
        .filter(
            m ->
                m.getCadence()
                    == com.safestep.platform.gamification.domain.model.valueobjects
                        .GamificationValueObjects.MissionCadence.DAILY)
        .findFirst()
        .ifPresent(
            m -> achievements.advanceMission(event.username(), m.getExternalId(), m.getGoal()));
    if (player.getCompletedSimulations() >= 1) {
      badges.findAll().stream()
          .filter(b -> b.getExternalId().contains("rcp") || b.getExternalId().contains("first"))
          .findFirst()
          .ifPresent(b -> achievements.unlockBadge(event.username(), b.getExternalId()));
    }
  }
}
