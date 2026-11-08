package com.safestep.platform.gamification.domain.repositories;

import com.safestep.platform.gamification.domain.model.aggregates.PlayerProgress;
import java.util.List;
import java.util.Optional;

public interface PlayerProgressRepository {
  Optional<PlayerProgress> findByUsername(String username);

  List<PlayerProgress> findLeaderboard();

  PlayerProgress save(PlayerProgress value);
}
