package app.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import app.dto.ActivityImageRequest;
import app.dto.ActivityImageResponse;

public interface ActivityImageService {

    ActivityImageResponse addImage(ActivityImageRequest request);

    List<ActivityImageResponse> addImages(String activityId, MultipartFile[] files);

    List<ActivityImageResponse> getImagesByActivityId(String activityId);

    ActivityImageResponse getImageById(Long imageId);

    boolean deleteImage(Long imageId);
}
