package com.safestep.platform.experimentation.application.queryservices;

import com.safestep.platform.experimentation.domain.model.queries.GetExperimentProgressQuery;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.ExperimentProgress;
import java.util.List;

/** Query service of the experimentation bounded context. */
public interface ExperimentationQueryService {
  /** Returns how many users each variant of each experiment has, without any outcome. */
  List<ExperimentProgress> handle(GetExperimentProgressQuery query);
}
