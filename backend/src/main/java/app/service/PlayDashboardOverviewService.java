package app.service;

import app.dto.PlayDashboardOverviewRequest;
import app.dto.PlayDashboardOverviewResponse;

public interface PlayDashboardOverviewService {

    PlayDashboardOverviewResponse getOverview(
            PlayDashboardOverviewRequest request);
}