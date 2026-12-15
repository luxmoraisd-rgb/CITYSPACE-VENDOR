package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import app.dao.ActivityListingDao;
import app.dto.ActivityListingRequest;
import app.dto.ActivityListingResponse;
import app.service.ActivityListingService;
import app.util.CloudinaryImageUtil;

@Service
public class ActivityListingServiceImpl implements ActivityListingService {

    private final ActivityListingDao activityListingDao;
    private final CloudinaryImageUtil cloudinaryImageUtil;

    public ActivityListingServiceImpl(
            ActivityListingDao activityListingDao,
            CloudinaryImageUtil cloudinaryImageUtil) {
        this.activityListingDao = activityListingDao;
        this.cloudinaryImageUtil = cloudinaryImageUtil;
    }

    @Override
    public List<ActivityListingResponse> getAllActivities() {
        List<ActivityListingResponse> items = activityListingDao.getAllActivities();
        items.forEach(this::signImage);
        return items;
    }

    @Override
    public List<ActivityListingResponse> searchActivities(ActivityListingRequest request) {
        List<ActivityListingResponse> items = activityListingDao.searchActivities(request);
        items.forEach(this::signImage);
        return items;
    }

    private void signImage(ActivityListingResponse item) {
        if (item != null && StringUtils.hasText(item.getImage())) {
            item.setImage(cloudinaryImageUtil.toSignedUrl(item.getImage()));
        }
    }
}
