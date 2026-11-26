package com.safestep.platform.experimentation.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.experimentation.domain.model.aggregates.ExitFeedback;
import com.safestep.platform.experimentation.domain.repositories.ExitFeedbackRepository;
import com.safestep.platform.experimentation.infrastructure.persistence.jpa.entities.ExitFeedbackPersistenceEntity;
import com.safestep.platform.experimentation.infrastructure.persistence.jpa.repositories.ExitFeedbackPersistenceRepository;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link ExitFeedbackRepository} on top of Spring Data. */
@Repository
public class ExitFeedbackRepositoryImpl implements ExitFeedbackRepository {
  private final ExitFeedbackPersistenceRepository repository;

  /** Creates the {@code ExitFeedbackRepositoryImpl} with the collaborators it depends on. */
  public ExitFeedbackRepositoryImpl(ExitFeedbackPersistenceRepository repository) {
    this.repository = repository;
  }

  /** Saves the given feedback. */
  @Override
  public ExitFeedback save(ExitFeedback feedback) {
    var entity = new ExitFeedbackPersistenceEntity();
    entity.setUserKey(feedback.getUserKey());
    entity.setReason(feedback.getReason());
    entity.setStepIndex(feedback.getStepIndex());
    entity.setFreeText(feedback.getFreeText());
    entity.setSubmittedAt(feedback.getCreatedAt());
    feedback.setId(repository.save(entity).getId());
    return feedback;
  }
}
