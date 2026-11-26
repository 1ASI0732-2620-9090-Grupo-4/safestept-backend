package com.safestep.platform.experimentation.application.internal.outboundservices.acl;

import com.safestep.platform.experimentation.application.commandservices.ExperimentationCommandService;
import com.safestep.platform.experimentation.application.internal.domainservices.ExperimentCatalog;
import com.safestep.platform.experimentation.domain.model.commands.AssignExperimentsCommand;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentDefinition;
import com.safestep.platform.experimentation.interfaces.acl.ExperimentationContextFacade;
import org.springframework.stereotype.Service;

/** Anti-corruption layer implementation of {@link ExperimentationContextFacade}. */
@Service
public class ExperimentationContextFacadeImpl implements ExperimentationContextFacade {
  private final ExperimentationCommandService commands;
  private final ExperimentCatalog catalog;

  /** Creates the facade with the collaborators it depends on. */
  public ExperimentationContextFacadeImpl(
      ExperimentationCommandService commands, ExperimentCatalog catalog) {
    this.commands = commands;
    this.catalog = catalog;
  }

  /** Returns the variant of the experiment for the given user. */
  @Override
  public String variantFor(String username, boolean eligible, String experiment) {
    var definition = catalog.find(experiment);
    if (definition.isEmpty()) {
      return null;
    }
    var assigned = commands.handle(new AssignExperimentsCommand(username, eligible));
    return assigned
        .assignments()
        .getOrDefault(experiment, definition.map(ExperimentDefinition::standardVariant).get());
  }
}
