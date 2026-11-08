package com.safestep.platform.simulation.application.queryservices;

import com.safestep.platform.simulation.domain.model.aggregates.MedicalSimulation;
import com.safestep.platform.simulation.domain.model.aggregates.SimulationAttempt;
import com.safestep.platform.simulation.domain.model.queries.GetAllSimulationsQuery;
import com.safestep.platform.simulation.domain.model.queries.GetAttemptsByUsernameQuery;
import com.safestep.platform.simulation.domain.model.queries.GetSimulationBySlugQuery;
import java.util.List;
import java.util.Optional;

/** Query service of the medical simulation bounded context for simulation data. */
public interface SimulationQueryService {
  /** Handles the get all simulations query. */
  List<MedicalSimulation> handle(GetAllSimulationsQuery query);

  /** Handles the get simulation by slug query. */
  Optional<MedicalSimulation> handle(GetSimulationBySlugQuery query);

  /** Handles the get attempts by username query. */
  List<SimulationAttempt> handle(GetAttemptsByUsernameQuery query);
}
