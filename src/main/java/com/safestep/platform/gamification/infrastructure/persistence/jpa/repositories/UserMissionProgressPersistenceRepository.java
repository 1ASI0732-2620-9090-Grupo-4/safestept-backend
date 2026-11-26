package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.UserMissionProgressPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the user mission progress persistence entity. */
public interface UserMissionProgressPersistenceRepository
    extends JpaRepository<UserMissionProgressPersistenceEntity, Long> {
  /** Finds the user mission progress persistence entity by username and mission external id. */
  Optional<UserMissionProgressPersistenceEntity> findByUsernameAndMissionExternalId(
      String username, String missionId);
}
