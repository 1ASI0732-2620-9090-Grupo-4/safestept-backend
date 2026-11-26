package com.safestep.platform.simulation.application.commandservices;

import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;
import com.safestep.platform.simulation.domain.model.aggregates.SimulationAttempt;
import com.safestep.platform.simulation.domain.model.commands.CreateSimulationAttemptCommand;

/** Command service of the medical simulation bounded context for simulation attempt operations. */
public interface SimulationAttemptCommandService {
  /** Handles the create simulation attempt command. */
  Result<SimulationAttempt, ApplicationError> handle(CreateSimulationAttemptCommand command);
}
