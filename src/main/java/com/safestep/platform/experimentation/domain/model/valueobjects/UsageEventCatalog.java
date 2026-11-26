package com.safestep.platform.experimentation.domain.model.valueobjects;

import java.util.Map;
import java.util.Set;

/**
 * Tracking plan of the experiments: the usage events the applications can emit and the properties
 * each one may carry (section 8.2.8 of the report). Anything outside this catalog is rejected,
 * which keeps personal data out of the event log.
 */
public final class UsageEventCatalog {
  /** Event whose optional free text is stored apart from the event log. */
  public static final String EXIT_REASON = "simulation_exit_reason";

  /** Property of {@link #EXIT_REASON} that holds the free text typed by the user. */
  public static final String FREE_TEXT = "freeText";

  /** Reasons offered by the exit survey of question Q5. */
  public static final Set<String> EXIT_REASONS =
      Set.of("too-long", "too-hard", "coins-unclear", "interrupted", "other");

  private static final Map<String, Set<String>> ALLOWED =
      Map.ofEntries(
          Map.entry("account_registered", Set.of("priorExperience")),
          Map.entry("session_started", Set.of("balance")),
          Map.entry("welcome_guide_viewed", Set.of()),
          Map.entry("welcome_guide_step", Set.of("step")),
          Map.entry("welcome_guide_dismissed", Set.of("completed")),
          Map.entry(
              "simulation_started",
              Set.of("simulationId", "emergencyType", "difficulty", "entryPoint")),
          Map.entry("simulation_step_answered", Set.of("stepIndex", "correct")),
          Map.entry("simulation_exit_prompted", Set.of("stepIndex")),
          Map.entry(EXIT_REASON, Set.of("reason", "hasFreeText", "stepIndex", FREE_TEXT)),
          Map.entry(
              "simulation_completed",
              Set.of(
                  "simulationId",
                  "accuracy",
                  "passed",
                  "attemptNumber",
                  "earnedCoins",
                  "multiplier",
                  "passThreshold")),
          Map.entry("reward_preview_viewed", Set.of("previewCoins")),
          Map.entry("streak_updated", Set.of("streakDays", "bonusApplied")),
          Map.entry("coupon_viewed", Set.of("balance")),
          Map.entry("coupon_redeemed", Set.of("couponId", "costShown", "balanceBefore")),
          Map.entry("product_suggestion_shown", Set.of("variant", "productId")),
          Map.entry("product_opened", Set.of("productId", "fromSuggestion")),
          Map.entry("product_added_to_cart", Set.of("productId", "fromSuggestion")));

  private UsageEventCatalog() {}

  /** Tells whether the given event name belongs to the tracking plan. */
  public static boolean isKnown(String name) {
    return name != null && ALLOWED.containsKey(name);
  }

  /** Returns the properties the given event may carry, or an empty set for an unknown event. */
  public static Set<String> allowedProperties(String name) {
    return ALLOWED.getOrDefault(name, Set.of());
  }
}
