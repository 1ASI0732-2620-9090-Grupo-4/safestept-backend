package com.safestep.platform.gamification.domain.model.queries;

/** Query to get mission progress. */
public record GetMissionProgressQuery(String username, String missionId) {}
