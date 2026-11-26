package com.safestep.platform.analytics.application.queryservices;

import com.safestep.platform.analytics.domain.model.aggregates.AnalyticsSummary;
import com.safestep.platform.analytics.domain.model.aggregates.Certificate;
import com.safestep.platform.analytics.domain.model.queries.GetCertificatesQuery;
import com.safestep.platform.analytics.domain.model.queries.GetProgressQuery;
import com.safestep.platform.analytics.domain.model.queries.GetSummaryQuery;
import com.safestep.platform.analytics.domain.model.valueobjects.ProgressVisual;
import java.util.List;

/** Query service of the analytics bounded context for analytics data. */
public interface AnalyticsQueryService {
  /** Handles the get summary query. */
  AnalyticsSummary handle(GetSummaryQuery query);

  /** Handles the get progress query. */
  List<ProgressVisual> handle(GetProgressQuery query);

  /** Handles the get certificates query. */
  List<Certificate> handle(GetCertificatesQuery query);
}
