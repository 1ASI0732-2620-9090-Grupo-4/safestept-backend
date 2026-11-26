package com.safestep.platform.gamification.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.gamification.domain.model.aggregates.Badge;
import com.safestep.platform.gamification.domain.repositories.BadgeRepository;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.assemblers.GamificationPersistenceAssembler;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories.BadgePersistenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link BadgeRepository} on top of Spring Data. */
@Repository
public class BadgeRepositoryImpl implements BadgeRepository {
  private final BadgePersistenceRepository repository;

  /** Creates the {@code BadgeRepositoryImpl} with the collaborators it depends on. */
  public BadgeRepositoryImpl(BadgePersistenceRepository r) {
    repository = r;
  }

  /** Finds all badges. */
  public List<Badge> findAll() {
    return repository.findAll().stream().map(GamificationPersistenceAssembler::toDomain).toList();
  }

  /** Finds the badge by external id. */
  public Optional<Badge> findByExternalId(String id) {
    return repository.findByExternalId(id).map(GamificationPersistenceAssembler::toDomain);
  }

  /** Saves the given badge. */
  public Badge save(Badge d) {
    var s = repository.save(GamificationPersistenceAssembler.toEntity(d));
    d.setId(s.getId());
    return d;
  }

  /** Checks whether a badge exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }

  /** Deletes the given badge. */
  public void delete(Badge value) {
    repository.delete(GamificationPersistenceAssembler.toEntity(value));
  }
}
