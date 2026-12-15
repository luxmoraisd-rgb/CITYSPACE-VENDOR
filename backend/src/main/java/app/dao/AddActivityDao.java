
package app.dao;

import java.util.List;

import app.dto.AddActivityRequest;
import app.dto.AddActivityResponse;

public interface AddActivityDao {

    AddActivityResponse addActivity(AddActivityRequest request);

    AddActivityResponse getActivityById(String activityId);

    List<AddActivityResponse> getActivitiesByVendorId(String vendorId);

    AddActivityResponse updateActivity(String activityId, AddActivityRequest request);

    boolean deleteActivity(String activityId);
}
