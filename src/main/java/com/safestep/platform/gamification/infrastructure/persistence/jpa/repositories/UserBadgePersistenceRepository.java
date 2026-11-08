package com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories;

import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.UserBadgePersistenceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserBadgePersistenceRepository
    extends JpaRepository<UserBadgePersistenceEntity, Long> {
  boolean existsByUsernameAndBadgeExternalId(String username, String badgeId);

  List<UserBadgePersistenceEntity> findByUsername(String username);
}
