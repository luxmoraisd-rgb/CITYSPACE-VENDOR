
package app.dto;

import java.time.LocalTime;

public class ActivityWorkingHoursResponse {

    private Long workingHoursId;

    private String activityId;

    private Long vendorCategoryId;

    private String dayOfWeek;

    private LocalTime openTime;

    private LocalTime closeTime;

    private boolean closed;

    private String message;

    public Long getWorkingHoursId() {
        return workingHoursId;
    }

    public void setWorkingHoursId(Long workingHoursId) {
        this.workingHoursId = workingHoursId;
    }

    public String getActivityId() {
        return activityId;
    }

    public void setActivityId(String activityId) {
        this.activityId = activityId;
    }

    public Long getVendorCategoryId() {
        return vendorCategoryId;
    }

    public void setVendorCategoryId(Long vendorCategoryId) {
        this.vendorCategoryId = vendorCategoryId;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public LocalTime getOpenTime() {
        return openTime;
    }

    public void setOpenTime(LocalTime openTime) {
        this.openTime = openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(LocalTime closeTime) {
        this.closeTime = closeTime;
    }

    public boolean isClosed() {
        return closed;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
