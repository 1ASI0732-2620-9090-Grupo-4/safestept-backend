package com.safestep.platform.experimentation.application.internal.domainservices;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Derives the pseudonymous key that identifies a user in the experiment data. The key is a salted
 * SHA-256 fingerprint of the username, so the data never contains the name or the e-mail.
 */
@Component
public class UserKeyService {
  private static final int KEY_LENGTH = 16;

  private final String salt;

  /** Creates the service with the secret salt of the configuration. */
  public UserKeyService(
      @Value("${safestep.experiments.user-key-salt:safestep-experiments-salt}") String salt) {
    this.salt = salt;
  }

  /** Returns the pseudonymous key of the given username. */
  public String keyFor(String username) {
    try {
      var digest = MessageDigest.getInstance("SHA-256");
      var hash = digest.digest((salt + ":" + username).getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash).substring(0, KEY_LENGTH);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 is not available", e);
    }
  }
}
