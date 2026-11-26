package com.safestep.platform.experimentation.application.internal.queryservices;

import com.safestep.platform.experimentation.application.internal.domainservices.ExperimentCatalog;
import com.safestep.platform.experimentation.application.queryservices.ExperimentationQueryService;
import com.safestep.platform.experimentation.domain.model.queries.GetExperimentProgressQuery;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.ExperimentProgress;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.VariantProgress;
import com.safestep.platform.experimentation.domain.repositories.ExperimentAssignmentRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** Implementation of {@link ExperimentationQueryService}. */
@Service
public class ExperimentationQueryServiceImpl implements ExperimentationQueryService {
  private static final double PERCENT = 100.0;

  private final ExperimentAssignmentRepository assignments;
  private final ExperimentCatalog catalog;

  /** Creates the service with the collaborators it depends on. */
  public ExperimentationQueryServiceImpl(
      ExperimentAssignmentRepository assignments, ExperimentCatalog catalog) {
    this.assignments = assignments;
    this.catalog = catalog;
  }

  /** Returns how many users each variant of each experiment has, without any outcome. */
  @Override
  public List<ExperimentProgress> handle(GetExperimentProgressQuery query) {
    return catalog.all().stream()
        .map(
            experiment -> {
              var counts = assignments.countByVariant(experiment.name());
              var variants =
                  experiment.variants().stream()
                      .map(
                          variant -> {
                            long users = counts.getOrDefault(variant, 0L);
                            double percent =
                                Math.round(users * PERCENT * 10.0 / experiment.plannedPerVariant())
                                    / 10.0;
                            return new VariantProgress(variant, users, percent);
                          })
                      .toList();
              return new ExperimentProgress(
                  experiment.name(), experiment.active(), experiment.plannedPerVariant(), variants);
            })
        .toList();
  }
}
