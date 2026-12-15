
package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.ActivityOverviewDao;
import app.dto.ActivityOverviewResponse;
import app.service.ActivityOverviewService;

@Service
public class ActivityOverviewServiceImpl
        implements ActivityOverviewService {

    private final ActivityOverviewDao activityOverviewDao;

    public ActivityOverviewServiceImpl(
            ActivityOverviewDao activityOverviewDao) {

        this.activityOverviewDao = activityOverviewDao;
    }

    // GET - Retrieve all activity overviews
    @Override
    public List<ActivityOverviewResponse> getAllActivityOverviews() {

        return activityOverviewDao.getAllActivityOverviews();
    }

    // POST - Search overview by activity ID
    @Override
    public ActivityOverviewResponse getActivityOverview(
            String activityId) {

        return activityOverviewDao.getActivityOverview(activityId);
    }
}
