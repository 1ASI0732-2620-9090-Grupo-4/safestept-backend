package com.safestep.platform.commerce.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.commerce.domain.model.valueobjects.EmergencyKit;
import com.safestep.platform.commerce.domain.repositories.EmergencyKitRepository;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.EmergencyKitPersistenceEntity;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories.EmergencyKitPersistenceRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link EmergencyKitRepository} on top of Spring Data. */
@Repository
public class EmergencyKitRepositoryImpl implements EmergencyKitRepository {
  private final EmergencyKitPersistenceRepository repository;

  /** Creates the {@code EmergencyKitRepositoryImpl} with the collaborators it depends on. */
  public EmergencyKitRepositoryImpl(EmergencyKitPersistenceRepository repository) {
    this.repository = repository;
  }

  /** Finds all emergency kits. */
  public List<EmergencyKit> findAll() {
    return repository.findAll().stream()
        .map(
            e ->
                new EmergencyKit(
                    e.getId(),
                    e.getExternalId(),
                    e.getName(),
                    e.getDescription(),
                    e.getLevel(),
                    e.getIndividualPrice(),
                    e.getKitPrice(),
                    e.getSavings(),
                    e.getSavingsPercentage(),
                    e.getImageUrl(),
                    e.isPopular()))
        .toList();
  }

  /** Saves the given emergency kit. */
  public void save(EmergencyKit v) {
    var e = new EmergencyKitPersistenceEntity();
    e.setExternalId(v.externalId());
    e.setName(v.name());
    e.setDescription(v.description());
    e.setLevel(v.level());
    e.setIndividualPrice(v.individualPrice());
    e.setKitPrice(v.kitPrice());
    e.setSavings(v.savings());
    e.setSavingsPercentage(v.savingsPercentage());
    e.setImageUrl(v.imageUrl());
    e.setPopular(v.popular());
    repository.save(e);
  }

  /** Checks whether a emergency kit exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }
}
