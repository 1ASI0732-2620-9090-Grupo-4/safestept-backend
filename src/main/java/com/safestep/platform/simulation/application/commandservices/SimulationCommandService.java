package com.safestep.platform.simulation.application.commandservices;

import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;
import com.safestep.platform.simulation.domain.model.aggregates.MedicalSimulation;
import com.safestep.platform.simulation.domain.model.commands.CreateSimulationCommand;
import com.safestep.platform.simulation.domain.model.commands.DeleteSimulationCommand;
import com.safestep.platform.simulation.domain.model.commands.UpdateSimulationCommand;

/** Command service of the medical simulation bounded context for simulation operations. */
public interface SimulationCommandService {
  /** Handles the create simulation command. */
  Result<MedicalSimulation, ApplicationError> handle(CreateSimulationCommand command);

  /** Handles the update simulation command. */
  Result<MedicalSimulation, ApplicationError> handle(UpdateSimulationCommand command);

  /** Handles the delete simulation command. */
  Result<String, ApplicationError> handle(DeleteSimulationCommand command);
}
