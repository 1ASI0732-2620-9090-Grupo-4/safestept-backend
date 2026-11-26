package com.safestep.platform.simulation.interfaces.events;

import java.time.Instant;

/**
 * Integration event published when a simulation attempt is completed, for other bounded contexts.
 */
public record SimulationAttemptCompletedIntegrationEvent(
    String attemptId,
    String username,
    String simulationSlug,
    String simulationTitle,
    int score,
    double accuracy,
    int xpReward,
    int coinReward,
    Instant occurredOn) {}
