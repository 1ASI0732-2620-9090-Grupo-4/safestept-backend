package com.safestep.platform.commerce.domain.repositories;

import com.safestep.platform.commerce.domain.model.valueobjects.EmergencyKit;
import java.util.List;

/** Repository contract for the emergency kit aggregate. */
public interface EmergencyKitRepository {
  /** Finds all emergency kits. */
  List<EmergencyKit> findAll();

  /** Saves the given emergency kit. */
  void save(EmergencyKit kit);

  /** Checks whether a emergency kit exists for the given external id. */
  boolean existsByExternalId(String id);
}
