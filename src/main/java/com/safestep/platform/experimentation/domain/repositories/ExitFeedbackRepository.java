package com.safestep.platform.experimentation.domain.repositories;

import com.safestep.platform.experimentation.domain.model.aggregates.ExitFeedback;

/** Repository contract for the exit feedback aggregate. */
public interface ExitFeedbackRepository {
  /** Saves the given feedback. */
  ExitFeedback save(ExitFeedback feedback);
}
