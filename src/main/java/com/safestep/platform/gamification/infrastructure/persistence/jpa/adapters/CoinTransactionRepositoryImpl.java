package com.safestep.platform.gamification.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.gamification.domain.model.aggregates.CoinTransaction;
import com.safestep.platform.gamification.domain.repositories.CoinTransactionRepository;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.assemblers.GamificationPersistenceAssembler;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories.CoinTransactionPersistenceRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link CoinTransactionRepository} on top of Spring Data. */
@Repository
public class CoinTransactionRepositoryImpl implements CoinTransactionRepository {
  private final CoinTransactionPersistenceRepository repository;

  /** Creates the {@code CoinTransactionRepositoryImpl} with the collaborators it depends on. */
  public CoinTransactionRepositoryImpl(CoinTransactionPersistenceRepository r) {
    repository = r;
  }

  /** Finds the coin transactions by username. */
  public List<CoinTransaction> findByUsername(String u) {
    return repository.findByUsernameOrderByOccurredAtDesc(u).stream()
        .map(GamificationPersistenceAssembler::toDomain)
        .toList();
  }

  /** Saves the given coin transaction. */
  public CoinTransaction save(CoinTransaction d) {
    var s = repository.save(GamificationPersistenceAssembler.toEntity(d));
    d.setId(s.getId());
    return d;
  }

  /** Checks whether a coin transaction exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }
}
