package com.safestep.platform.gamification.application.commandservices;

import com.safestep.platform.gamification.domain.model.aggregates.Badge;
import com.safestep.platform.gamification.domain.model.aggregates.Mission;
import com.safestep.platform.gamification.domain.model.commands.CreateBadgeCommand;
import com.safestep.platform.gamification.domain.model.commands.CreateMissionCommand;
import com.safestep.platform.gamification.domain.model.commands.DeleteBadgeCommand;
import com.safestep.platform.gamification.domain.model.commands.DeleteMissionCommand;
import com.safestep.platform.gamification.domain.model.commands.UpdateBadgeCommand;
import com.safestep.platform.gamification.domain.model.commands.UpdateMissionCommand;
import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;

/** Command service of the gamification bounded context for gamification operations. */
public interface GamificationCommandService {
  /** Handles the create mission command. */
  Result<Mission, ApplicationError> handle(CreateMissionCommand command);

  /** Handles the update mission command. */
  Result<Mission, ApplicationError> handle(UpdateMissionCommand command);

  /** Handles the delete mission command. */
  Result<String, ApplicationError> handle(DeleteMissionCommand command);

  /** Handles the create badge command. */
  Result<Badge, ApplicationError> handle(CreateBadgeCommand command);

  /** Handles the update badge command. */
  Result<Badge, ApplicationError> handle(UpdateBadgeCommand command);

  /** Handles the delete badge command. */
  Result<String, ApplicationError> handle(DeleteBadgeCommand command);
}
