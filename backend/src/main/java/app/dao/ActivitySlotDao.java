
package app.dao;

import java.util.List;

import app.dto.ActivitySlotRequest;
import app.dto.ActivitySlotResponse;

public interface ActivitySlotDao {

    ActivitySlotResponse addSlot(ActivitySlotRequest request);

    List<ActivitySlotResponse> getSlotsByActivityId(String activityId);

    ActivitySlotResponse getSlotById(String slotId);

    ActivitySlotResponse updateSlot(String slotId, ActivitySlotRequest request);

    boolean deleteSlot(String slotId);
}
