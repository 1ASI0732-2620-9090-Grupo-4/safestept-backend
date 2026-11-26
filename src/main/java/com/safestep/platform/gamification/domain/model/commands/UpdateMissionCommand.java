package com.safestep.platform.gamification.domain.model.commands;

import com.safestep.platform.gamification.domain.model.aggregates.Mission;

/** Command to update mission. */
public record UpdateMissionCommand(String missionId, Mission mission) {}
