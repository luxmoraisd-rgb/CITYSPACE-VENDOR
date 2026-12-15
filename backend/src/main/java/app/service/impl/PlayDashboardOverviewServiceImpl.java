package app.service.impl;

import app.dao.PlayDashboardOverviewDao;
import app.dto.PlayDashboardOverviewRequest;
import app.dto.PlayDashboardOverviewResponse;
import app.service.PlayDashboardOverviewService;

import org.springframework.stereotype.Service;

@Service
public class PlayDashboardOverviewServiceImpl
        implements PlayDashboardOverviewService {

    private final PlayDashboardOverviewDao dao;

    public PlayDashboardOverviewServiceImpl(
            PlayDashboardOverviewDao dao) {
        this.dao = dao;
    }

    @Override
    public PlayDashboardOverviewResponse getOverview(
            PlayDashboardOverviewRequest request) {

        return dao.getOverview(request);
    }
}