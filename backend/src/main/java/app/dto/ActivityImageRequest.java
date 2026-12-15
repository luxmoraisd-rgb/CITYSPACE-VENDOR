package app.dto;

import jakarta.validation.constraints.NotBlank;

public class ActivityImageRequest {

    @NotBlank(message = "Activity ID is required")
    private String activityId;

    @NotBlank(message = "Image URL is required")
    private String imageUrl;

    public String getActivityId() {
        return activityId;
    }

    public void setActivityId(String activityId) {
        this.activityId = activityId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
