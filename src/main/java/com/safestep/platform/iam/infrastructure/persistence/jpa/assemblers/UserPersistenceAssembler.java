package com.safestep.platform.iam.infrastructure.persistence.jpa.assemblers;

import com.safestep.platform.iam.domain.model.aggregates.User;
import com.safestep.platform.iam.infrastructure.persistence.jpa.entities.UserPersistenceEntity;
import java.util.HashSet;

/** Static assembler between IAM user domain and persistence representations. */
public final class UserPersistenceAssembler {

  private UserPersistenceAssembler() {}

  /** Converts the given user persistence entity into a user. */
  public static User toDomainFromPersistence(UserPersistenceEntity entity) {
    if (entity == null) {
      return null;
    }
    var domain = new User();
    domain.setId(entity.getId());
    domain.setUsername(entity.getUsername());
    domain.setPassword(entity.getPassword());
    domain.setRoles(
        entity.getRoles().stream()
            .map(RolePersistenceAssembler::toDomainFromPersistence)
            .collect(java.util.stream.Collectors.toSet()));
    domain.setEnabled(entity.isEnabled());
    domain.setAccountNonLocked(entity.isAccountNonLocked());
    domain.setAccountNonExpired(entity.isAccountNonExpired());
    domain.setCredentialsNonExpired(entity.isCredentialsNonExpired());
    return domain;
  }

  /** Converts the given user into a user persistence entity. */
  public static UserPersistenceEntity toPersistenceFromDomain(User user) {
    if (user == null) {
      return null;
    }
    var entity = new UserPersistenceEntity();
    // Only set ID if the user is being updated (has a non-null ID)
    // For new users, leave ID null to allow JPA to generate it
    if (user.getId() != null) {
      entity.setId(user.getId());
    }
    entity.setUsername(user.getUsername());
    entity.setPassword(user.getPassword());
    entity.setEnabled(user.isEnabled());
    entity.setAccountNonLocked(user.isAccountNonLocked());
    entity.setAccountNonExpired(user.isAccountNonExpired());
    entity.setCredentialsNonExpired(user.isCredentialsNonExpired());
    entity.setRoles(
        user.getRoles() == null
            ? new HashSet<>()
            : user.getRoles().stream()
                .map(RolePersistenceAssembler::toPersistenceFromDomain)
                .collect(java.util.stream.Collectors.toSet()));
    return entity;
  }
}
