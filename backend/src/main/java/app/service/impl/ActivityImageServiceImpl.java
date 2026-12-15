package app.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import app.dao.ActivityImageDao;
import app.dto.ActivityImageRequest;
import app.dto.ActivityImageResponse;
import app.service.ActivityImageService;
import app.service.CloudinaryImageDeleteService;
import app.util.CloudinaryImageUtil;

@Service
public class ActivityImageServiceImpl implements ActivityImageService {

    private static final Logger logger = LoggerFactory.getLogger(ActivityImageServiceImpl.class);

    private final ActivityImageDao activityImageDao;
    private final CloudinaryImageUtil cloudinaryImageUtil;
    private final CloudinaryImageDeleteService cloudinaryImageDeleteService;

    public ActivityImageServiceImpl(
            ActivityImageDao activityImageDao,
            CloudinaryImageUtil cloudinaryImageUtil,
            CloudinaryImageDeleteService cloudinaryImageDeleteService) {
        this.activityImageDao = activityImageDao;
        this.cloudinaryImageUtil = cloudinaryImageUtil;
        this.cloudinaryImageDeleteService = cloudinaryImageDeleteService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityImageResponse addImage(ActivityImageRequest request) {
        if (request == null || !StringUtils.hasText(request.getActivityId())) {
            throw new IllegalArgumentException("Activity ID is required");
        }
        if (!StringUtils.hasText(request.getImageUrl())) {
            throw new IllegalArgumentException("Image URL is required");
        }

        String activityId = request.getActivityId().trim();
        String storedUrl = cloudinaryImageUtil.uploadIfDataUrl(
                request.getImageUrl(),
                "cityspace/activities/" + activityId
        );

        ActivityImageRequest normalized = new ActivityImageRequest();
        normalized.setActivityId(activityId);
        normalized.setImageUrl(storedUrl);

        ActivityImageResponse response = activityImageDao.addImage(normalized);
        if (response == null) {
            throw new IllegalStateException("Failed to save activity image");
        }

        response.setMessage("Activity image added successfully");
        return signImage(response);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ActivityImageResponse> addImages(String activityId, MultipartFile[] files) {
        if (!StringUtils.hasText(activityId)) {
            throw new IllegalArgumentException("Activity ID is required");
        }
        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("Please select at least one image");
        }

        String trimmedId = activityId.trim();
        List<String> imageUrls = cloudinaryImageUtil.storeFiles(
                "cityspace/activities/" + trimmedId,
                files
        );

        List<ActivityImageResponse> responses = new ArrayList<>();
        try {
            for (String imageUrl : imageUrls) {
                ActivityImageRequest request = new ActivityImageRequest();
                request.setActivityId(trimmedId);
                request.setImageUrl(imageUrl);

                ActivityImageResponse response = activityImageDao.addImage(request);
                if (response == null) {
                    throw new IllegalStateException("Failed to save activity image");
                }
                response.setMessage("Activity image added successfully");
                responses.add(signImage(response));
            }
            return responses;
        } catch (RuntimeException ex) {
            for (String uploadedUrl : imageUrls) {
                try {
                    cloudinaryImageDeleteService.deleteFile(uploadedUrl);
                } catch (Exception ignored) {
                }
            }
            throw ex;
        }
    }

    @Override
    public List<ActivityImageResponse> getImagesByActivityId(String activityId) {
        if (!StringUtils.hasText(activityId)) {
            throw new IllegalArgumentException("Activity ID is required");
        }
        List<ActivityImageResponse> images = activityImageDao.getImagesByActivityId(activityId);
        images.forEach(this::signImage);
        return images;
    }

    @Override
    public ActivityImageResponse getImageById(Long imageId) {
        if (imageId == null || imageId <= 0) {
            throw new IllegalArgumentException("Valid image ID is required");
        }
        ActivityImageResponse response = activityImageDao.getImageById(imageId);
        if (response == null) {
            throw new IllegalArgumentException("Activity image not found: " + imageId);
        }
        return signImage(response);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteImage(Long imageId) {
        if (imageId == null || imageId <= 0) {
            throw new IllegalArgumentException("Valid image ID is required");
        }

        ActivityImageResponse existing = activityImageDao.getImageById(imageId);
        if (existing == null) {
            throw new IllegalArgumentException("Activity image not found: " + imageId);
        }

        boolean deleted = activityImageDao.deleteImage(imageId);
        if (!deleted) {
            throw new IllegalArgumentException("Activity image not found: " + imageId);
        }

        if (StringUtils.hasText(existing.getImageUrl())) {
            try {
                cloudinaryImageDeleteService.deleteFile(existing.getImageUrl());
            } catch (Exception ex) {
                logger.warn("Failed to delete Cloudinary activity image {}: {}", existing.getImageUrl(), ex.getMessage());
            }
        }
        return true;
    }

    private ActivityImageResponse signImage(ActivityImageResponse response) {
        if (response != null && StringUtils.hasText(response.getImageUrl())) {
            response.setImageUrl(cloudinaryImageUtil.toSignedUrl(response.getImageUrl()));
        }
        return response;
    }
}
