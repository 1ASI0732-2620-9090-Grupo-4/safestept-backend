package com.safestep.platform.gamification.interfaces.acl;

/**
 * Facade that exposes gamification context data of the gamification bounded context to other
 * contexts.
 */
public interface GamificationContextFacade {
  /** Returns the gamification progress snapshot of the given user. */
  ProgressSnapshot progressByUsername(String username);

  /** Spends the coins. */
  boolean spendCoins(String username, int amount, String couponId, String couponTitle);

  /** Read-only snapshot (progress snapshot) exposed through the gamification facade. */
  record ProgressSnapshot(int level, int xp, int safeCoins, int streak, int completedSimulations) {}
}
