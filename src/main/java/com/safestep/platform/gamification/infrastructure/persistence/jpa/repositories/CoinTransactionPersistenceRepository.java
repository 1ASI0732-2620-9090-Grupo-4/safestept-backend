package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.CoinTransactionPersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the coin transaction persistence entity. */
public interface CoinTransactionPersistenceRepository
    extends JpaRepository<CoinTransactionPersistenceEntity, Long> {
  /** Checks whether a coin transaction exists for the given external id. */
  boolean existsByExternalId(String id);

  /** Finds the coin transaction persistence entities by username. */
  List<CoinTransactionPersistenceEntity> findByUsernameOrderByOccurredAtDesc(String username);
}
