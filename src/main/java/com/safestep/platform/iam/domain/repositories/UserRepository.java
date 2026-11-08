package com.safestep.platform.iam.domain.repositories;

import com.safestep.platform.iam.domain.model.aggregates.User;
import java.util.List;
import java.util.Optional;

/** IAM user repository port. */
public interface UserRepository {
  /** Finds the user by id. */
  Optional<User> findById(Long id);

  /** Finds the user by username. */
  Optional<User> findByUsername(String username);

  /** Finds all users. */
  List<User> findAll();

  /** Saves the given user. */
  User save(User user);

  /** Checks whether a user exists for the given username. */
  boolean existsByUsername(String username);
}
