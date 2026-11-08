package com.safestep.platform.iam.domain.repositories;

import com.safestep.platform.iam.domain.model.entities.Role;
import com.safestep.platform.iam.domain.model.valueobjects.Roles;
import java.util.List;
import java.util.Optional;

/** IAM role repository port. */
public interface RoleRepository {
  /** Finds the role by name. */
  Optional<Role> findByName(Roles name);

  /** Finds all roles. */
  List<Role> findAll();

  /** Saves the given role. */
  Role save(Role role);

  /** Checks whether a role exists for the given name. */
  boolean existsByName(Roles name);
}
