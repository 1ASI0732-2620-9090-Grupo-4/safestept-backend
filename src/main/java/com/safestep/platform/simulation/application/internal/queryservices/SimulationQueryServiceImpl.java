package com.safestep.platform.simulation.application.internal.queryservices;

import com.safestep.platform.simulation.application.queryservices.SimulationQueryService;
import com.safestep.platform.simulation.domain.model.aggregates.MedicalSimulation;
import com.safestep.platform.simulation.domain.model.aggregates.SimulationAttempt;
import com.safestep.platform.simulation.domain.model.queries.GetAllSimulationsQuery;
import com.safestep.platform.simulation.domain.model.queries.GetAttemptsByUsernameQuery;
import com.safestep.platform.simulation.domain.model.queries.GetSimulationBySlugQuery;
import com.safestep.platform.simulation.domain.repositories.MedicalSimulationRepository;
import com.safestep.platform.simulation.domain.repositories.SimulationAttemptRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Implementation of {@link SimulationQueryService}. */
@Service
public class SimulationQueryServiceImpl implements SimulationQueryService {

  private final MedicalSimulationRepository simulationRepository;
  private final SimulationAttemptRepository attemptRepository;

  /** Creates the {@code SimulationQueryServiceImpl} with the collaborators it depends on. */
  public SimulationQueryServiceImpl(
      MedicalSimulationRepository simulationRepository,
      SimulationAttemptRepository attemptRepository) {
    this.simulationRepository = simulationRepository;
    this.attemptRepository = attemptRepository;
  }

  @Override
  public List<MedicalSimulation> handle(GetAllSimulationsQuery query) {
    return simulationRepository.findAll();
  }

  @Override
  public Optional<MedicalSimulation> handle(GetSimulationBySlugQuery query) {
    return simulationRepository.findBySlug(query.slug());
  }

  @Override
  public List<SimulationAttempt> handle(GetAttemptsByUsernameQuery query) {
    return attemptRepository.findByUsername(query.username());
  }
}
