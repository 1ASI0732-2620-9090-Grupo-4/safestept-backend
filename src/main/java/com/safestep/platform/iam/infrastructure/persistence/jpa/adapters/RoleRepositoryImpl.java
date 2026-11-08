package com.safestep.platform.iam.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.iam.domain.model.entities.Role;
import com.safestep.platform.iam.domain.model.valueobjects.Roles;
import com.safestep.platform.iam.domain.repositories.RoleRepository;
import com.safestep.platform.iam.infrastructure.persistence.jpa.assemblers.RolePersistenceAssembler;
import com.safestep.platform.iam.infrastructure.persistence.jpa.repositories.RolePersistenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Repository adapter that bridges the IAM role domain repository port with Spring Data JPA. */
@Repository
public class RoleRepositoryImpl implements RoleRepository {

  private final RolePersistenceRepository rolePersistenceRepository;

  /** Creates the {@code RoleRepositoryImpl} with the collaborators it depends on. */
  public RoleRepositoryImpl(RolePersistenceRepository rolePersistenceRepository) {
    this.rolePersistenceRepository = rolePersistenceRepository;
  }

  @Override
  public Optional<Role> findByName(Roles name) {
    return rolePersistenceRepository
        .findByName(name)
        .map(RolePersistenceAssembler::toDomainFromPersistence);
  }

  @Override
  public List<Role> findAll() {
    return rolePersistenceRepository.findAll().stream()
        .map(RolePersistenceAssembler::toDomainFromPersistence)
        .toList();
  }

  @Override
  public Role save(Role role) {
    var saved =
        rolePersistenceRepository.save(RolePersistenceAssembler.toPersistenceFromDomain(role));
    return RolePersistenceAssembler.toDomainFromPersistence(saved);
  }

  @Override
  public boolean existsByName(Roles name) {
    return rolePersistenceRepository.existsByName(name);
  }
}
