package com.safestep.platform.simulation.application.commandservices;

import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;
import com.safestep.platform.simulation.domain.model.aggregates.SimulationAttempt;
import com.safestep.platform.simulation.domain.model.commands.CreateSimulationAttemptCommand;

public interface SimulationAttemptCommandService {
  Result<SimulationAttempt, ApplicationError> handle(CreateSimulationAttemptCommand command);
}
