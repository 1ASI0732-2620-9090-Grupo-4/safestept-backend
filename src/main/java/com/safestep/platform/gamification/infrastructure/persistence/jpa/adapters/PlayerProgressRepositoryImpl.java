package com.safestep.platform.gamification.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.gamification.domain.model.aggregates.PlayerProgress;
import com.safestep.platform.gamification.domain.repositories.PlayerProgressRepository;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.assemblers.GamificationPersistenceAssembler;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories.PlayerProgressPersistenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link PlayerProgressRepository} on top of Spring Data. */
@Repository
public class PlayerProgressRepositoryImpl implements PlayerProgressRepository {
  private final PlayerProgressPersistenceRepository repository;

  /** Creates the {@code PlayerProgressRepositoryImpl} with the collaborators it depends on. */
  public PlayerProgressRepositoryImpl(PlayerProgressPersistenceRepository r) {
    repository = r;
  }

  /** Finds the player progress by username. */
  public Optional<PlayerProgress> findByUsername(String u) {
    return repository.findByUsername(u).map(GamificationPersistenceAssembler::toDomain);
  }

  /** Finds the leaderboard. */
  public List<PlayerProgress> findLeaderboard() {
    return repository.findAllByOrderByXpDesc().stream()
        .map(GamificationPersistenceAssembler::toDomain)
        .toList();
  }

  /** Saves the given player progress. */
  public PlayerProgress save(PlayerProgress d) {
    var saved = repository.save(GamificationPersistenceAssembler.toEntity(d));
    d.setId(saved.getId());
    return d;
  }
}
