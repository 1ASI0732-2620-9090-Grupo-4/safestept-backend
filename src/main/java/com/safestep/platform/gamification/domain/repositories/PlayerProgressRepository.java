package com.safestep.platform.gamification.domain.repositories;

import com.safestep.platform.gamification.domain.model.aggregates.PlayerProgress;
import java.util.List;
import java.util.Optional;

/** Repository contract for the player progress aggregate. */
public interface PlayerProgressRepository {
  /** Finds the player progress by username. */
  Optional<PlayerProgress> findByUsername(String username);

  /** Finds the leaderboard. */
  List<PlayerProgress> findLeaderboard();

  /** Saves the given player progress. */
  PlayerProgress save(PlayerProgress value);
}
