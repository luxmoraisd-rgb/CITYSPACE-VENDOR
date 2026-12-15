
package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.ActivitySlotDao;
import app.dto.ActivitySlotRequest;
import app.dto.ActivitySlotResponse;
import app.service.ActivitySlotService;

@Service
public class ActivitySlotServiceImpl implements ActivitySlotService {

    private final ActivitySlotDao activitySlotDao;

    public ActivitySlotServiceImpl(ActivitySlotDao activitySlotDao) {
        this.activitySlotDao = activitySlotDao;
    }

    @Override
    public ActivitySlotResponse addSlot(ActivitySlotRequest request) {
        return activitySlotDao.addSlot(request);
    }

    @Override
    public List<ActivitySlotResponse> getSlotsByActivityId(String activityId) {
        return activitySlotDao.getSlotsByActivityId(activityId);
    }

    @Override
    public ActivitySlotResponse getSlotById(String slotId) {
        return activitySlotDao.getSlotById(slotId);
    }

    @Override
    public ActivitySlotResponse updateSlot(String slotId, ActivitySlotRequest request) {
        return activitySlotDao.updateSlot(slotId, request);
    }

    @Override
    public boolean deleteSlot(String slotId) {
        return activitySlotDao.deleteSlot(slotId);
    }
}
