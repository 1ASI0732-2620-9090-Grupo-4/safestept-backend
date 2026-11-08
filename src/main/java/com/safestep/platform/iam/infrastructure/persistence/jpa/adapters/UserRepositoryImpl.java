package com.safestep.platform.iam.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.iam.domain.model.aggregates.User;
import com.safestep.platform.iam.domain.repositories.UserRepository;
import com.safestep.platform.iam.infrastructure.persistence.jpa.assemblers.UserPersistenceAssembler;
import com.safestep.platform.iam.infrastructure.persistence.jpa.repositories.UserPersistenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Repository adapter that bridges the IAM user domain repository port with Spring Data JPA. */
@Repository
public class UserRepositoryImpl implements UserRepository {

  private final UserPersistenceRepository userPersistenceRepository;

  /** Creates the {@code UserRepositoryImpl} with the collaborators it depends on. */
  public UserRepositoryImpl(UserPersistenceRepository userPersistenceRepository) {
    this.userPersistenceRepository = userPersistenceRepository;
  }

  @Override
  public Optional<User> findById(Long id) {
    return userPersistenceRepository
        .findById(id)
        .map(UserPersistenceAssembler::toDomainFromPersistence);
  }

  @Override
  public Optional<User> findByUsername(String username) {
    return userPersistenceRepository
        .findByUsername(username)
        .map(UserPersistenceAssembler::toDomainFromPersistence);
  }

  @Override
  public List<User> findAll() {
    return userPersistenceRepository.findAll().stream()
        .map(UserPersistenceAssembler::toDomainFromPersistence)
        .toList();
  }

  @Override
  public User save(User user) {
    var saved =
        userPersistenceRepository.save(UserPersistenceAssembler.toPersistenceFromDomain(user));
    return UserPersistenceAssembler.toDomainFromPersistence(saved);
  }

  @Override
  public boolean existsByUsername(String username) {
    return userPersistenceRepository.existsByUsername(username);
  }
}
