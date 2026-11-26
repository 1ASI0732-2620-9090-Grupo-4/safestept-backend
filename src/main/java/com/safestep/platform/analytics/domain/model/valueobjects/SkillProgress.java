package com.safestep.platform.analytics.domain.model.valueobjects;

/** Value object that represents the skill progress. */
public record SkillProgress(String skill, int progress) {
  /** Validates the invariants of the skill progress. */
  public SkillProgress {
    if (skill == null || skill.isBlank()) {
      throw new IllegalArgumentException("skill must not be null or blank");
    }
    if (progress < 0 || progress > 100) {
      throw new IllegalArgumentException("progress must be between 0 and 100");
    }
  }
}
