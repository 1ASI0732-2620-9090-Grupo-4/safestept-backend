package com.safestep.platform.gamification.domain.model.valueobjects;

/** Value objects of the gamification bounded context. */
public final class GamificationValueObjects {
  private GamificationValueObjects() {}

  /** Value object that represents the experience points. */
  public record ExperiencePoints(int value) {
    /** Validates the invariants of the experience points. */
    public ExperiencePoints {
      if (value < 0) {
        throw new IllegalArgumentException("XP cannot be negative");
      }
    }
  }

  /** Value object that represents the safe coins. */
  public record SafeCoins(int value) {
    /** Validates the invariants of the safe coins. */
    public SafeCoins {
      if (value < 0) {
        throw new IllegalArgumentException("Coins cannot be negative");
      }
    }
  }

  /** Value object that represents the player level. */
  public record PlayerLevel(int value) {
    /** Validates the invariants of the player level. */
    public PlayerLevel {
      if (value < 1) {
        throw new IllegalArgumentException("Level must be positive");
      }
    }
  }

  /** Enumeration of the mission cadence values. */
  public enum MissionCadence {
    DAILY,
    WEEKLY,
    MONTHLY;

    /**
     * Resolves the mission cadence that matches the given text, using a default value when it is
     * null or unknown.
     */
    public static MissionCadence from(String v) {
      if (v == null) {
        return DAILY;
      }
      var n = v.toUpperCase();
      if (n.contains("SEMAN") || n.contains("WEEK")) {
        return WEEKLY;
      }
      if (n.contains("MENS") || n.contains("MONTH")) {
        return MONTHLY;
      }
      return DAILY;
    }
  }

  /** Enumeration of the badge rarity values. */
  public enum BadgeRarity {
    COMMON,
    RARE,
    EPIC,
    LEGENDARY;

    /**
     * Resolves the badge rarity that matches the given text, using a default value when it is null
     * or unknown.
     */
    public static BadgeRarity from(String v) {
      if (v == null) {
        return COMMON;
      }
      var n = v.toUpperCase();
      if (n.contains("RAR")) {
        return RARE;
      }
      if (n.contains("EP")) {
        return EPIC;
      }
      if (n.contains("LEG")) {
        return LEGENDARY;
      }
      return COMMON;
    }
  }
}
