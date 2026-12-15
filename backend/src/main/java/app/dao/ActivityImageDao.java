
package app.dao;

import java.util.List;

import app.dto.ActivityImageRequest;
import app.dto.ActivityImageResponse;

public interface ActivityImageDao {

    ActivityImageResponse addImage(ActivityImageRequest request);

    List<ActivityImageResponse> getImagesByActivityId(String activityId);

    ActivityImageResponse getImageById(Long imageId);

    boolean deleteImage(Long imageId);
}
