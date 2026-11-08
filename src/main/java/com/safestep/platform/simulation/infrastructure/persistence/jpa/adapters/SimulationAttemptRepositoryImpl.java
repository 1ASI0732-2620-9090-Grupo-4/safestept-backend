package com.safestep.platform.simulation.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.simulation.domain.model.aggregates.SimulationAttempt;
import com.safestep.platform.simulation.domain.repositories.SimulationAttemptRepository;
import com.safestep.platform.simulation.infrastructure.persistence.jpa.assemblers.SimulationPersistenceAssembler;
import com.safestep.platform.simulation.infrastructure.persistence.jpa.repositories.SimulationAttemptPersistenceRepository;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** JPA adapter that implements {@link SimulationAttemptRepository} on top of Spring Data. */
@Repository
public class SimulationAttemptRepositoryImpl implements SimulationAttemptRepository {
  private final SimulationAttemptPersistenceRepository repository;
  private final ApplicationEventPublisher publisher;

  /** Creates the {@code SimulationAttemptRepositoryImpl} with the collaborators it depends on. */
  public SimulationAttemptRepositoryImpl(
      SimulationAttemptPersistenceRepository repository, ApplicationEventPublisher publisher) {
    this.repository = repository;
    this.publisher = publisher;
  }

  /** Saves the given simulation attempt. */
  @Transactional
  public SimulationAttempt save(SimulationAttempt value) {
    var saved =
        SimulationPersistenceAssembler.toDomain(
            repository.save(SimulationPersistenceAssembler.toPersistence(value)));
    value.domainEvents().forEach(publisher::publishEvent);
    value.clearDomainEvents();
    return saved;
  }

  /** Finds the simulation attempts by username. */
  @Transactional(readOnly = true)
  public List<SimulationAttempt> findByUsername(String username) {
    return repository.findByUsernameOrderByStartedAtDesc(username).stream()
        .map(SimulationPersistenceAssembler::toDomain)
        .toList();
  }

  /** Checks whether a simulation attempt exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }
}
