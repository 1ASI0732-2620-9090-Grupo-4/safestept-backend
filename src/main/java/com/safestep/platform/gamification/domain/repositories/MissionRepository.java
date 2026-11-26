package com.safestep.platform.gamification.domain.repositories;

import com.safestep.platform.gamification.domain.model.aggregates.Mission;
import java.util.List;
import java.util.Optional;

/** Repository contract for the mission aggregate. */
public interface MissionRepository {
  /** Finds all missions. */
  List<Mission> findAll();

  /** Finds the mission by external id. */
  Optional<Mission> findByExternalId(String id);

  /** Saves the given mission. */
  Mission save(Mission value);

  /** Checks whether a mission exists for the given external id. */
  boolean existsByExternalId(String id);

  /** Deletes the given mission. */
  void delete(Mission value);
}
