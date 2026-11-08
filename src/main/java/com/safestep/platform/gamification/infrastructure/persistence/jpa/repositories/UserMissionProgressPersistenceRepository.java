package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.UserMissionProgressPersistenceEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserMissionProgressPersistenceRepository
    extends JpaRepository<UserMissionProgressPersistenceEntity, Long> {
  Optional<UserMissionProgressPersistenceEntity> findByUsernameAndMissionExternalId(
      String username, String missionId);
}
