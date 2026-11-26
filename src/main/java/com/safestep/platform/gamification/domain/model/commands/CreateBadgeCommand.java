package com.safestep.platform.gamification.domain.model.commands;

import com.safestep.platform.gamification.domain.model.aggregates.Badge;

/** Command to create badge. */
public record CreateBadgeCommand(Badge badge) {}
