package com.safestep.platform.experimentation.domain.model.valueobjects;

import java.util.List;

/**
 * Definition of an experiment: its name, whether it is running, the variants users can be assigned
 * to, the experience shown when the experiment is not applicable and the planned sample per
 * variant.
 *
 * @param name experiment name, also used to compute the variant of a user
 * @param active whether new assignments are being made
 * @param variants variant labels; the assignment spreads users evenly among them
 * @param standardVariant variant that reproduces the current experience of the product
 * @param plannedPerVariant sample size planned per variant (section 8.2.5 of the report)
 */
public record ExperimentDefinition(
    String name,
    boolean active,
    List<String> variants,
    String standardVariant,
    int plannedPerVariant) {

  /** Experiment that shows or hides the welcome guide (question Q1). */
  public static final String WELCOME_GUIDE = "welcome-guide";

  /** Experiment that varies the price of the first coupon (question Q7). */
  public static final String COUPON_PRICE = "coupon-price";
}
