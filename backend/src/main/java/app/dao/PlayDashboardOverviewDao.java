package app.dao;

import app.dto.PlayDashboardOverviewResponse;
import app.dto.PlayDashboardOverviewRequest;

public interface PlayDashboardOverviewDao {

    PlayDashboardOverviewResponse getOverview(
            PlayDashboardOverviewRequest request);
}