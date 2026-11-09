package com.safestep.platform.gamification.domain.model.valueobjects;

/**
 * Reward rules for a completed simulation attempt.
 *
 * <p>An attempt is <em>successful</em> when its accuracy reaches {@link #PASS_THRESHOLD}. Only
 * successful attempts pay SafeCoins, and each successful attempt of the same simulation by the same
 * player pays half of the previous one: the multiplier is {@code 1 / 2^k}, where {@code k} is the
 * number of earlier successful attempts. Experience points are proportional to the accuracy.
 */
public final class RewardPolicy {
  /** Minimum accuracy, from 0 to 1, for an attempt to be successful. */
  public static final double PASS_THRESHOLD = 0.7;

  private RewardPolicy() {}

  /**
   * Result of applying the reward rules to one attempt.
   *
   * @param successful whether the attempt reached the pass threshold
   * @param multiplier coin multiplier applied to the attempt, 0 when it is not successful
   * @param coins SafeCoins earned
   * @param xp experience points earned
   */
  public record Reward(boolean successful, double multiplier, int coins, int xp) {}

  /**
   * Tells whether an accuracy is enough to count as a successful attempt.
   *
   * @param accuracy accuracy of the attempt, from 0 to 1
   * @return true when the accuracy reaches the pass threshold
   */
  public static boolean isSuccessful(double accuracy) {
    return accuracy >= PASS_THRESHOLD;
  }

  /**
   * Calculates the reward of an attempt.
   *
   * @param baseCoins SafeCoins that the simulation pays for a perfect first attempt
   * @param baseXp experience points that the simulation pays for a perfect attempt
   * @param accuracy accuracy of the attempt, from 0 to 1
   * @param priorSuccessfulAttempts successful attempts of the same simulation by the same player
   * @return the coins and experience points earned
   */
  public static Reward calculate(
      int baseCoins, int baseXp, double accuracy, long priorSuccessfulAttempts) {
    boolean successful = isSuccessful(accuracy);
    double multiplier = successful ? Math.pow(0.5, priorSuccessfulAttempts) : 0.0;
    int coins = (int) Math.floor(baseCoins * accuracy * multiplier);
    int xp = (int) Math.floor(baseXp * accuracy);
    return new Reward(successful, multiplier, Math.max(coins, 0), Math.max(xp, 0));
  }
}
