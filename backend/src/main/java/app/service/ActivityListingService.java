
package app.service;

import java.util.List;

import app.dto.ActivityListingRequest;
import app.dto.ActivityListingResponse;

public interface ActivityListingService {

    List<ActivityListingResponse> getAllActivities();

    List<ActivityListingResponse> searchActivities(
            ActivityListingRequest request);
}
