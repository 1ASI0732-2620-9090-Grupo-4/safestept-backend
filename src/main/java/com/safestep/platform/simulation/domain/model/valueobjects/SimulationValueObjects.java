package com.safestep.platform.simulation.domain.model.valueobjects;

/** Value objects of the medical simulation bounded context. */
public final class SimulationValueObjects {
  private SimulationValueObjects() {}

  /** Value object that represents the simulation slug. */
  public record SimulationSlug(String value) {
    /** Validates the invariants of the simulation slug. */
    public SimulationSlug {
      if (value == null || value.isBlank()) {
        throw new IllegalArgumentException("Simulation slug is required");
      }
    }
  }

  /** Value object that represents the simulation reward. */
  public record SimulationReward(int xp, int coins) {
    /** Validates the invariants of the simulation reward. */
    public SimulationReward {
      if (xp < 0 || coins < 0) {
        throw new IllegalArgumentException("Rewards cannot be negative");
      }
    }
  }

  /** Value object that represents the score. */
  public record Score(int value) {
    /** Validates the invariants of the score. */
    public Score {
      if (value < 0 || value > 100) {
        throw new IllegalArgumentException("Score must be between 0 and 100");
      }
    }
  }

  /** Enumeration of the difficulty values. */
  public enum Difficulty {
    BASIC,
    INTERMEDIATE,
    ADVANCED;

    /**
     * Resolves the difficulty that matches the given text, using a default value when it is null or
     * unknown.
     */
    public static Difficulty from(String value) {
      if (value == null) {
        return BASIC;
      }
      var normalized = value.toUpperCase().replace('Á', 'A').replace('É', 'E');
      if (normalized.contains("INTER")) {
        return INTERMEDIATE;
      }
      if (normalized.contains("AVAN") || normalized.contains("ADV")) {
        return ADVANCED;
      }
      return BASIC;
    }
  }

  /** Enumeration of the attempt mode values. */
  public enum AttemptMode {
    PRACTICE,
    EVALUATION,
    GUIDED;

    /**
     * Resolves the attempt mode that matches the given text, using a default value when it is null
     * or unknown.
     */
    public static AttemptMode from(String value) {
      if (value == null) {
        return PRACTICE;
      }
      try {
        return valueOf(value.toUpperCase());
      } catch (Exception ignored) {
        return PRACTICE;
      }
    }
  }

  /** Enumeration of the attempt status values. */
  public enum AttemptStatus {
    IN_PROGRESS,
    COMPLETED
  }
}
