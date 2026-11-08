package com.safestep.platform.gamification.domain.repositories;

import java.util.Set;

/** Repository contract for the player achievement aggregate. */
public interface PlayerAchievementRepository {
  /** Advances the mission. */
  void advanceMission(String username, String missionId, int goal);

  /** Returns the progress the given user has made on the given mission. */
  int missionProgress(String username, String missionId);

  /** Unlocks the badge. */
  void unlockBadge(String username, String badgeId);

  /** Returns the ids of the badges the given user has unlocked. */
  Set<String> unlockedBadgeIds(String username);
}
