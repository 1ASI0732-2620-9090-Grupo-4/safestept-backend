package com.safestep.platform.gamification.interfaces.rest.resources;

/** REST resource for leaderboard. */
public record LeaderboardResource(int rank, String name, int xp, int streak) {}
