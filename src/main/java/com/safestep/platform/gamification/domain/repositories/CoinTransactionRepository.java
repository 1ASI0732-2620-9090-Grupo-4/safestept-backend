package com.safestep.platform.gamification.domain.repositories;

import com.safestep.platform.gamification.domain.model.aggregates.CoinTransaction;
import java.util.List;

/** Repository contract for the coin transaction aggregate. */
public interface CoinTransactionRepository {
  /** Finds the coin transactions by username. */
  List<CoinTransaction> findByUsername(String username);

  /** Saves the given coin transaction. */
  CoinTransaction save(CoinTransaction value);

  /** Checks whether a coin transaction exists for the given external id. */
  boolean existsByExternalId(String id);
}
