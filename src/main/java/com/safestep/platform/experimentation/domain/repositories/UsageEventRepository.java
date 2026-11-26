package com.safestep.platform.experimentation.domain.repositories;

import com.safestep.platform.experimentation.domain.model.aggregates.UsageEvent;

/** Repository contract for the usage event aggregate. */
public interface UsageEventRepository {
  /** Checks whether an event with the given identifier was already stored. */
  boolean existsByEventId(String eventId);

  /** Saves the given event. */
  UsageEvent save(UsageEvent event);
}
