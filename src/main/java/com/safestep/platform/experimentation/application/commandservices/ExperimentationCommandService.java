package com.safestep.platform.experimentation.application.commandservices;

import com.safestep.platform.experimentation.domain.model.commands.AssignExperimentsCommand;
import com.safestep.platform.experimentation.domain.model.commands.RecordUsageEventsCommand;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.RecordResult;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.UserExperiments;

/** Command service of the experimentation bounded context. */
public interface ExperimentationCommandService {
  /** Validates and stores a batch of usage events. */
  RecordResult handle(RecordUsageEventsCommand command);

  /** Returns the variants of the active experiments of a user, recording the new ones. */
  UserExperiments handle(AssignExperimentsCommand command);
}
