package com.safestep.platform.simulation.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.simulation.domain.model.aggregates.MedicalSimulation;
import com.safestep.platform.simulation.domain.repositories.MedicalSimulationRepository;
import com.safestep.platform.simulation.infrastructure.persistence.jpa.assemblers.SimulationPersistenceAssembler;
import com.safestep.platform.simulation.infrastructure.persistence.jpa.repositories.MedicalSimulationPersistenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** JPA adapter that implements {@link MedicalSimulationRepository} on top of Spring Data. */
@Repository
public class MedicalSimulationRepositoryImpl implements MedicalSimulationRepository {
  private final MedicalSimulationPersistenceRepository repository;

  /** Creates the {@code MedicalSimulationRepositoryImpl} with the collaborators it depends on. */
  public MedicalSimulationRepositoryImpl(MedicalSimulationPersistenceRepository repository) {
    this.repository = repository;
  }

  /** Finds all medical simulations. */
  @Transactional(readOnly = true)
  public List<MedicalSimulation> findAll() {
    return repository.findAll().stream().map(SimulationPersistenceAssembler::toDomain).toList();
  }

  /** Finds the medical simulation by slug. */
  @Transactional(readOnly = true)
  public Optional<MedicalSimulation> findBySlug(String slug) {
    return repository.findBySlug(slug).map(SimulationPersistenceAssembler::toDomain);
  }

  /** Saves the given medical simulation. */
  @Transactional
  public MedicalSimulation save(MedicalSimulation value) {
    return SimulationPersistenceAssembler.toDomain(
        repository.save(SimulationPersistenceAssembler.toPersistence(value)));
  }

  /** Checks whether a medical simulation exists for the given slug. */
  public boolean existsBySlug(String slug) {
    return repository.existsBySlug(slug);
  }

  /** Deletes the given medical simulation. */
  @Transactional
  public void delete(MedicalSimulation simulation) {
    repository.delete(SimulationPersistenceAssembler.toPersistence(simulation));
  }
}
