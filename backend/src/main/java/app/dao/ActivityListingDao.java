
package app.dao;

import java.util.List;

import app.dto.ActivityListingRequest;
import app.dto.ActivityListingResponse;

public interface ActivityListingDao {

    List<ActivityListingResponse> getAllActivities();

    List<ActivityListingResponse> searchActivities(
            ActivityListingRequest request);
}
