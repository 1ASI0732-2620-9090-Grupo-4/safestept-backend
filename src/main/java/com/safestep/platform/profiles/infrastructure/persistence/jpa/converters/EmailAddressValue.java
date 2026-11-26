package com.safestep.platform.profiles.infrastructure.persistence.jpa.converters;

/** JPA converter for the email address value type. */
public record EmailAddressValue(String address) {
  /** Validates the invariants of the email address value. */
  public EmailAddressValue {
    if (address == null || address.isBlank()) {
      throw new IllegalArgumentException("address must not be null or blank");
    }
  }
}
