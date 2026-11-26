package com.safestep.platform.gamification.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.gamification.domain.model.aggregates.CoinSpend;
import com.safestep.platform.gamification.domain.repositories.CoinSpendRepository;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.assemblers.GamificationPersistenceAssembler;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories.CoinSpendPersistenceRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link CoinSpendRepository} on top of Spring Data. */
@Repository
public class CoinSpendRepositoryImpl implements CoinSpendRepository {
  private final CoinSpendPersistenceRepository repository;

  /** Creates the {@code CoinSpendRepositoryImpl} with the collaborators it depends on. */
  public CoinSpendRepositoryImpl(CoinSpendPersistenceRepository r) {
    repository = r;
  }

  /** Finds the coin spends by username. */
  public List<CoinSpend> findByUsername(String u) {
    return repository.findByUsernameOrderBySpentAtDesc(u).stream()
        .map(GamificationPersistenceAssembler::toDomain)
        .toList();
  }

  /** Saves the given coin spend. */
  public CoinSpend save(CoinSpend d) {
    var s = repository.save(GamificationPersistenceAssembler.toEntity(d));
    d.setId(s.getId());
    return d;
  }

  /** Checks whether a coin spend exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }
}
