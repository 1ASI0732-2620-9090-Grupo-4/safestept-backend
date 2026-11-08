package com.safestep.platform.simulation.application.internal.outboundservices.acl;

import com.safestep.platform.simulation.domain.repositories.SimulationAttemptRepository;
import com.safestep.platform.simulation.interfaces.acl.SimulationContextFacade;
import java.util.List;
import org.springframework.stereotype.Service;

/** Anti-corruption layer implementation {@link SimulationContextFacade}. */
@Service
public class SimulationContextFacadeImpl implements SimulationContextFacade {
  private final SimulationAttemptRepository attempts;

  /** Creates the {@code SimulationContextFacadeImpl} with the collaborators it depends on. */
  public SimulationContextFacadeImpl(SimulationAttemptRepository r) {
    attempts = r;
  }

  /** Returns the simulation attempts of the given user as snapshots. */
  public List<AttemptSnapshot> attemptsByUsername(String u) {
    return attempts.findByUsername(u).stream()
        .map(
            a ->
                new AttemptSnapshot(
                    a.getExternalId(),
                    a.getSimulationSlug(),
                    a.getScore(),
                    a.getTotalSteps(),
                    a.getCorrectSteps(),
                    a.getTimeElapsed(),
                    a.getCompletedAt(),
                    a.getErrors().stream().map(e -> e.description()).toList()))
        .toList();
  }
}
