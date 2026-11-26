package com.safestep.platform.iam.application.internal.commandservices;

import com.safestep.platform.iam.application.commandservices.RoleCommandService;
import com.safestep.platform.iam.domain.model.commands.SeedRolesCommand;
import com.safestep.platform.iam.domain.model.entities.Role;
import com.safestep.platform.iam.domain.model.valueobjects.Roles;
import com.safestep.platform.iam.domain.repositories.RoleRepository;
import java.util.Arrays;
import org.springframework.stereotype.Service;

/** Implementation of {@link RoleCommandService} to handle {@link SeedRolesCommand}. */
@Service
public class RoleCommandServiceImpl implements RoleCommandService {

  private final RoleRepository roleRepository;

  /** Creates the {@code RoleCommandServiceImpl} with the collaborators it depends on. */
  public RoleCommandServiceImpl(RoleRepository roleRepository) {
    this.roleRepository = roleRepository;
  }

  @Override
  public void handle(SeedRolesCommand command) {
    Arrays.stream(Roles.values())
        .forEach(
            role -> {
              if (!roleRepository.existsByName(role)) {
                roleRepository.save(new Role(Roles.valueOf(role.name())));
              }
            });
  }
}
