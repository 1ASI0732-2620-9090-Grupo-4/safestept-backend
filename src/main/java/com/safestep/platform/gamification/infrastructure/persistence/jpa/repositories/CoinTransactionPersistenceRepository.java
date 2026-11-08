package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.CoinTransactionPersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoinTransactionPersistenceRepository
    extends JpaRepository<CoinTransactionPersistenceEntity, Long> {
  boolean existsByExternalId(String id);

  List<CoinTransactionPersistenceEntity> findByUsernameOrderByOccurredAtDesc(String username);
}
