package app.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import app.dao.ActivityImageDao;
import app.dao.AddActivityDao;
import app.dto.ActivityImageResponse;
import app.dto.AddActivityRequest;
import app.dto.AddActivityResponse;
import app.service.AddActivityService;
import app.service.CloudinaryImageDeleteService;
import app.util.CloudinaryImageUtil;

@Service
public class AddActivityServiceImpl implements AddActivityService {

    private static final Logger logger = LoggerFactory.getLogger(AddActivityServiceImpl.class);

    private final AddActivityDao addActivityDao;
    private final ActivityImageDao activityImageDao;
    private final CloudinaryImageUtil cloudinaryImageUtil;
    private final CloudinaryImageDeleteService cloudinaryImageDeleteService;

    public AddActivityServiceImpl(
            AddActivityDao addActivityDao,
            ActivityImageDao activityImageDao,
            CloudinaryImageUtil cloudinaryImageUtil,
            CloudinaryImageDeleteService cloudinaryImageDeleteService) {
        this.addActivityDao = addActivityDao;
        this.activityImageDao = activityImageDao;
        this.cloudinaryImageUtil = cloudinaryImageUtil;
        this.cloudinaryImageDeleteService = cloudinaryImageDeleteService;
    }

    @Override
    public AddActivityResponse addActivity(AddActivityRequest request) {
        if (request != null && StringUtils.hasText(request.getImage())) {
            String vendorSegment = StringUtils.hasText(request.getVendorId())
                    ? request.getVendorId().trim()
                    : "common";
            request.setImage(cloudinaryImageUtil.uploadIfDataUrl(
                    request.getImage(),
                    "cityspace/activities/" + vendorSegment + "/banners"
            ));
        }
        return signImage(addActivityDao.addActivity(request));
    }

    @Override
    public AddActivityResponse getActivityById(String activityId) {
        return signImage(addActivityDao.getActivityById(activityId));
    }

    @Override
    public List<AddActivityResponse> getActivitiesByVendorId(String vendorId) {
        List<AddActivityResponse> activities = addActivityDao.getActivitiesByVendorId(vendorId);
        activities.forEach(this::signImage);
        return activities;
    }

    @Override
    public AddActivityResponse updateActivity(String activityId, AddActivityRequest request) {
        if (request != null && StringUtils.hasText(request.getImage())) {
            String vendorSegment = StringUtils.hasText(request.getVendorId())
                    ? request.getVendorId().trim()
                    : activityId;
            request.setImage(cloudinaryImageUtil.uploadIfDataUrl(
                    request.getImage(),
                    "cityspace/activities/" + vendorSegment + "/banners"
            ));
        }
        return signImage(addActivityDao.updateActivity(activityId, request));
    }

    @Override
    public boolean deleteActivity(String activityId) {
        AddActivityResponse existing = null;
        try {
            existing = addActivityDao.getActivityById(activityId);
        } catch (Exception ignored) {
            // Let deleteActivity handle non-existent IDs consistently.
        }
        List<ActivityImageResponse> galleryImages = List.of();
        try {
            galleryImages = activityImageDao.getImagesByActivityId(activityId);
        } catch (Exception ignored) {
        }

        boolean deleted = addActivityDao.deleteActivity(activityId);
        if (deleted) {
            if (existing != null && StringUtils.hasText(existing.getImage())) {
                deleteCloudinaryQuietly(existing.getImage());
            }
            for (ActivityImageResponse img : galleryImages) {
                if (img != null && StringUtils.hasText(img.getImageUrl())) {
                    deleteCloudinaryQuietly(img.getImageUrl());
                }
            }
        }
        return deleted;
    }

    private AddActivityResponse signImage(AddActivityResponse response) {
        if (response != null && StringUtils.hasText(response.getImage())) {
            response.setImage(cloudinaryImageUtil.toSignedUrl(response.getImage()));
        }
        return response;
    }

    private void deleteCloudinaryQuietly(String url) {
        try {
            cloudinaryImageDeleteService.deleteFile(url);
        } catch (Exception ex) {
            logger.warn("Failed to delete Cloudinary activity image {}: {}", url, ex.getMessage());
        }
    }
}
