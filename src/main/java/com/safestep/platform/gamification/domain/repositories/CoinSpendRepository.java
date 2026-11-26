package com.safestep.platform.gamification.domain.repositories;

import com.safestep.platform.gamification.domain.model.aggregates.CoinSpend;
import java.util.List;

/** Repository contract for the coin spend aggregate. */
public interface CoinSpendRepository {
  /** Finds the coin spends by username. */
  List<CoinSpend> findByUsername(String username);

  /** Saves the given coin spend. */
  CoinSpend save(CoinSpend value);

  /** Checks whether a coin spend exists for the given external id. */
  boolean existsByExternalId(String id);
}
