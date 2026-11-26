package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.CoinSpendPersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the coin spend persistence entity. */
public interface CoinSpendPersistenceRepository
    extends JpaRepository<CoinSpendPersistenceEntity, Long> {
  /** Checks whether a coin spend exists for the given external id. */
  boolean existsByExternalId(String id);

  /** Finds the coin spend persistence entities by username. */
  List<CoinSpendPersistenceEntity> findByUsernameOrderBySpentAtDesc(String username);
}
