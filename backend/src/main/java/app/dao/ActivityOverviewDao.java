
package app.dao;

import java.util.List;

import app.dto.ActivityOverviewResponse;

public interface ActivityOverviewDao {

    List<ActivityOverviewResponse> getAllActivityOverviews();

    ActivityOverviewResponse getActivityOverview(String activityId);
}
