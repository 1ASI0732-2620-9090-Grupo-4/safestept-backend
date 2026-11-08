package com.safestep.platform.iam.application.internal.queryservices;

import com.safestep.platform.iam.application.queryservices.RoleQueryService;
import com.safestep.platform.iam.domain.model.entities.Role;
import com.safestep.platform.iam.domain.model.queries.GetAllRolesQuery;
import com.safestep.platform.iam.domain.model.queries.GetRoleByNameQuery;
import com.safestep.platform.iam.domain.repositories.RoleRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Application service that resolves IAM role read queries. */
@Service
public class RoleQueryServiceImpl implements RoleQueryService {
  private final RoleRepository roleRepository;

  /** Creates the {@code RoleQueryServiceImpl} with the collaborators it depends on. */
  public RoleQueryServiceImpl(RoleRepository roleRepository) {
    this.roleRepository = roleRepository;
  }

  @Override
  public List<Role> handle(GetAllRolesQuery query) {
    return roleRepository.findAll();
  }

  @Override
  public Optional<Role> handle(GetRoleByNameQuery query) {
    return roleRepository.findByName(query.name());
  }
}
