package com.safestep.platform.experimentation.application.internal.domainservices;

import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentDefinition;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Assigns a variant to a user from the user key and the experiment name. The result depends only
 * on those two values, so it is random across users, stable for each user, reproducible and
 * independent between experiments (section 8.2.4 of the report).
 */
public final class VariantAssigner {
  private VariantAssigner() {}

  /** Returns the variant of the user, or the standard one when the experiment is not running. */
  public static String variantFor(String userKey, ExperimentDefinition experiment) {
    if (!experiment.active()) {
      return experiment.standardVariant();
    }
    try {
      var digest = MessageDigest.getInstance("SHA-256");
      var hash =
          digest.digest((experiment.name() + ":" + userKey).getBytes(StandardCharsets.UTF_8));
      long bucket = Integer.toUnsignedLong(ByteBuffer.wrap(hash, 0, 4).getInt());
      return experiment.variants().get((int) (bucket % experiment.variants().size()));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 is not available", e);
    }
  }
}
