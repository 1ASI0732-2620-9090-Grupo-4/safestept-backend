package com.safestep.platform.gamification.domain.model.commands;

import com.safestep.platform.gamification.domain.model.aggregates.Mission;

/** Command to create mission. */
public record CreateMissionCommand(Mission mission) {}
