package com.safestep.platform.gamification.application.queryservices;

import com.safestep.platform.gamification.domain.model.aggregates.Badge;
import com.safestep.platform.gamification.domain.model.aggregates.CoinTransaction;
import com.safestep.platform.gamification.domain.model.aggregates.Mission;
import com.safestep.platform.gamification.domain.model.aggregates.PlayerProgress;
import com.safestep.platform.gamification.domain.model.queries.GetBadgesQuery;
import com.safestep.platform.gamification.domain.model.queries.GetCoinTransactionsQuery;
import com.safestep.platform.gamification.domain.model.queries.GetLeaderboardQuery;
import com.safestep.platform.gamification.domain.model.queries.GetMissionProgressQuery;
import com.safestep.platform.gamification.domain.model.queries.GetMissionsQuery;
import com.safestep.platform.gamification.domain.model.queries.GetSummaryQuery;
import com.safestep.platform.gamification.domain.model.queries.GetUnlockedBadgeIdsQuery;
import java.util.List;
import java.util.Set;

/** Query service of the gamification bounded context for gamification data. */
public interface GamificationQueryService {
  /** Handles the get summary query. */
  PlayerProgress handle(GetSummaryQuery query);

  /** Handles the get missions query. */
  List<Mission> handle(GetMissionsQuery query);

  /** Handles the get mission progress query. */
  int handle(GetMissionProgressQuery query);

  /** Handles the get badges query. */
  List<Badge> handle(GetBadgesQuery query);

  /** Handles the get unlocked badge ids query. */
  Set<String> handle(GetUnlockedBadgeIdsQuery query);

  /** Handles the get leaderboard query. */
  List<PlayerProgress> handle(GetLeaderboardQuery query);

  /** Handles the get coin transactions query. */
  List<CoinTransaction> handle(GetCoinTransactionsQuery query);
}
