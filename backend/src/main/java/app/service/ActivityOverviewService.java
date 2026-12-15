
package app.service;

import java.util.List;

import app.dto.ActivityOverviewResponse;

public interface ActivityOverviewService {

    // GET - Retrieve all activity overviews
    List<ActivityOverviewResponse> getAllActivityOverviews();

    // POST - Search overview by activity ID
    ActivityOverviewResponse getActivityOverview(String activityId);
}
