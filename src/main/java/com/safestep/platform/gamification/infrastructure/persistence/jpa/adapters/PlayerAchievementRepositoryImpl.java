package com.safestep.platform.gamification.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.gamification.domain.repositories.PlayerAchievementRepository;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.UserBadgePersistenceEntity;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.entities.UserMissionProgressPersistenceEntity;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories.UserBadgePersistenceRepository;
import com.safestep.platform.gamification.infrastructure.persistence.jpa.repositories.UserMissionProgressPersistenceRepository;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link PlayerAchievementRepository} on top of Spring Data. */
@Repository
public class PlayerAchievementRepositoryImpl implements PlayerAchievementRepository {
  private final UserMissionProgressPersistenceRepository missions;
  private final UserBadgePersistenceRepository badges;

  /** Creates the {@code PlayerAchievementRepositoryImpl} with the collaborators it depends on. */
  public PlayerAchievementRepositoryImpl(
      UserMissionProgressPersistenceRepository m, UserBadgePersistenceRepository b) {
    missions = m;
    badges = b;
  }

  /** Advances the mission. */
  public void advanceMission(String u, String id, int goal) {
    var e =
        missions
            .findByUsernameAndMissionExternalId(u, id)
            .orElseGet(
                () -> {
                  var value = new UserMissionProgressPersistenceEntity();
                  value.setUsername(u);
                  value.setMissionExternalId(id);
                  return value;
                });
    e.setProgress(Math.min(goal, e.getProgress() + 1));
    e.setCompleted(e.getProgress() >= goal);
    missions.save(e);
  }

  /** Returns the progress the given user has made on the given mission. */
  public int missionProgress(String u, String id) {
    return missions
        .findByUsernameAndMissionExternalId(u, id)
        .map(UserMissionProgressPersistenceEntity::getProgress)
        .orElse(0);
  }

  /** Unlocks the badge. */
  public void unlockBadge(String u, String id) {
    if (badges.existsByUsernameAndBadgeExternalId(u, id)) {
      return;
    }
    var e = new UserBadgePersistenceEntity();
    e.setUsername(u);
    e.setBadgeExternalId(id);
    e.setUnlockedAt(Instant.now());
    badges.save(e);
  }

  /** Returns the ids of the badges the given user has unlocked. */
  public Set<String> unlockedBadgeIds(String u) {
    var ids = new HashSet<String>();
    badges.findByUsername(u).forEach(e -> ids.add(e.getBadgeExternalId()));
    return ids;
  }
}
