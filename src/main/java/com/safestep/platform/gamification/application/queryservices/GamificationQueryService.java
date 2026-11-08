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

public interface GamificationQueryService {
  PlayerProgress handle(GetSummaryQuery query);

  List<Mission> handle(GetMissionsQuery query);

  int handle(GetMissionProgressQuery query);

  List<Badge> handle(GetBadgesQuery query);

  Set<String> handle(GetUnlockedBadgeIdsQuery query);

  List<PlayerProgress> handle(GetLeaderboardQuery query);

  List<CoinTransaction> handle(GetCoinTransactionsQuery query);
}
