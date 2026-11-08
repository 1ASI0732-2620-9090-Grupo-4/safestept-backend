package com.safestep.platform.gamification.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.gamification.domain.model.aggregates.Mission;
import com.safestep.platform.gamification.domain.repositories.MissionRepository;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.assemblers.GamificationPersistenceAssembler;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories.MissionPersistenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link MissionRepository} on top of Spring Data. */
@Repository
public class MissionRepositoryImpl implements MissionRepository {
  private final MissionPersistenceRepository repository;

  /** Creates the {@code MissionRepositoryImpl} with the collaborators it depends on. */
  public MissionRepositoryImpl(MissionPersistenceRepository r) {
    repository = r;
  }

  /** Finds all missions. */
  public List<Mission> findAll() {
    return repository.findAll().stream().map(GamificationPersistenceAssembler::toDomain).toList();
  }

  /** Finds the mission by external id. */
  public Optional<Mission> findByExternalId(String id) {
    return repository.findByExternalId(id).map(GamificationPersistenceAssembler::toDomain);
  }

  /** Saves the given mission. */
  public Mission save(Mission d) {
    var s = repository.save(GamificationPersistenceAssembler.toEntity(d));
    d.setId(s.getId());
    return d;
  }

  /** Checks whether a mission exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }

  /** Deletes the given mission. */
  public void delete(Mission value) {
    repository.delete(GamificationPersistenceAssembler.toEntity(value));
  }
}
