package com.safestep.platform.experimentation.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.experimentation.infrastructure.persistence.jpa.entities.ExitFeedbackPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the exit feedback persistence entity. */
public interface ExitFeedbackPersistenceRepository
    extends JpaRepository<ExitFeedbackPersistenceEntity, Long> {}
