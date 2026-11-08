package com.safestep.platform.iam.application.internal.queryservices;

import com.safestep.platform.iam.application.queryservices.UserQueryService;
import com.safestep.platform.iam.domain.model.aggregates.User;
import com.safestep.platform.iam.domain.model.queries.GetAllUsersQuery;
import com.safestep.platform.iam.domain.model.queries.GetUserByIdQuery;
import com.safestep.platform.iam.domain.model.queries.GetUserByUsernameQuery;
import com.safestep.platform.iam.domain.repositories.UserRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Application service that resolves IAM user read queries. */
@Service
public class UserQueryServiceImpl implements UserQueryService {
  private final UserRepository userRepository;

  /** Creates the {@code UserQueryServiceImpl} with the collaborators it depends on. */
  public UserQueryServiceImpl(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public List<User> handle(GetAllUsersQuery query) {
    return userRepository.findAll();
  }

  @Override
  public Optional<User> handle(GetUserByIdQuery query) {
    return userRepository.findById(query.userId());
  }

  @Override
  public Optional<User> handle(GetUserByUsernameQuery query) {
    return userRepository.findByUsername(query.username());
  }
}
