package com.safestep.platform.experimentation.domain.model.valueobjects;

import java.util.List;
import java.util.Map;

/** Result value objects returned by the services of the experimentation context. */
public final class ExperimentValueObjects {
  private ExperimentValueObjects() {}

  /**
   * Experiments of a user.
   *
   * @param userKey pseudonymous key of the user
   * @param assignments variant of each experiment (the standard one when it does not apply)
   * @param active whether each experiment is running
   */
  public record UserExperiments(
      String userKey, Map<String, String> assignments, Map<String, Boolean> active) {}

  /**
   * Outcome of a batch of usage events.
   *
   * @param accepted events stored
   * @param duplicates events ignored because their identifier was already stored
   * @param rejected events refused, with the reason
   */
  public record RecordResult(int accepted, int duplicates, List<RejectedEvent> rejected) {}

  /**
   * An event refused by validation.
   *
   * @param eventId identifier of the event, when it had one
   * @param reason why it was refused
   */
  public record RejectedEvent(String eventId, String reason) {}

  /**
   * Collection progress of one variant. It carries counts only, never outcomes.
   *
   * @param variant variant label
   * @param users users assigned to the variant
   * @param percentOfPlanned percentage of the planned sample per variant, from 0 upwards
   */
  public record VariantProgress(String variant, long users, double percentOfPlanned) {}

  /**
   * Collection progress of one experiment.
   *
   * @param name experiment name
   * @param active whether it is running
   * @param plannedPerVariant planned sample per variant
   * @param variants progress of each variant
   */
  public record ExperimentProgress(
      String name, boolean active, int plannedPerVariant, List<VariantProgress> variants) {}
}
