package com.safestep.platform.gamification.domain.repositories;

import com.safestep.platform.gamification.domain.model.aggregates.Badge;
import java.util.List;
import java.util.Optional;

/** Repository contract for the badge aggregate. */
public interface BadgeRepository {
  /** Finds all badges. */
  List<Badge> findAll();

  /** Finds the badge by external id. */
  Optional<Badge> findByExternalId(String id);

  /** Saves the given badge. */
  Badge save(Badge value);

  /** Checks whether a badge exists for the given external id. */
  boolean existsByExternalId(String id);

  /** Deletes the given badge. */
  void delete(Badge value);
}
