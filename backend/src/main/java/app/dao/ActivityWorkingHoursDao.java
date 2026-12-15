
package app.dao;

import java.util.List;

import app.dto.ActivityWorkingHoursRequest;
import app.dto.ActivityWorkingHoursResponse;

public interface ActivityWorkingHoursDao {

    boolean activityExists(String activityId);

    List<ActivityWorkingHoursResponse> saveWorkingHours(
            String activityId,
            List<ActivityWorkingHoursRequest> requests);

    List<ActivityWorkingHoursResponse> getWorkingHours(
            String activityId);
}
