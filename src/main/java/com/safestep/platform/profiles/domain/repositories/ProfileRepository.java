package com.safestep.platform.profiles.domain.repositories;

import com.safestep.platform.profiles.domain.model.aggregates.Profile;
import com.safestep.platform.profiles.domain.model.valueobjects.EmailAddress;
import java.util.List;
import java.util.Optional;

/** Profile repository port. */
public interface ProfileRepository {
  /** Finds the profile by id. */
  Optional<Profile> findById(Long id);

  /** Finds the profile by email address. */
  Optional<Profile> findByEmailAddress(EmailAddress emailAddress);

  /** Finds all profiles. */
  List<Profile> findAll();

  /** Saves the given profile. */
  Profile save(Profile profile);

  /** Checks whether a profile exists for the given email address. */
  boolean existsByEmailAddress(EmailAddress emailAddress);
}
