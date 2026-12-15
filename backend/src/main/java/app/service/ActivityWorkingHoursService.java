
package app.service;

import java.util.List;

import app.dto.ActivityWorkingHoursRequest;
import app.dto.ActivityWorkingHoursResponse;

public interface ActivityWorkingHoursService {

    List<ActivityWorkingHoursResponse> saveWorkingHours(
            String activityId,
            List<ActivityWorkingHoursRequest> requests);

    List<ActivityWorkingHoursResponse> getWorkingHours(
            String activityId);
}
