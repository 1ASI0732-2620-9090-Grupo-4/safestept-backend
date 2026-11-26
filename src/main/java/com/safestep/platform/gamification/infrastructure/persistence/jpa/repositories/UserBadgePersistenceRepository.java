package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.UserBadgePersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the user badge persistence entity. */
public interface UserBadgePersistenceRepository
    extends JpaRepository<UserBadgePersistenceEntity, Long> {
  /** Checks whether a user badge exists for the given username and badge external id. */
  boolean existsByUsernameAndBadgeExternalId(String username, String badgeId);

  /** Finds the user badge persistence entities by username. */
  List<UserBadgePersistenceEntity> findByUsername(String username);
}
