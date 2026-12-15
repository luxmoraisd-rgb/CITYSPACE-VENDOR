
package app.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class ActivityOfferRequest {

    @NotBlank(message = "Activity ID is required")
    private String activityId;

    @NotBlank(message = "Offer title is required")
    private String offerTitle;

    private String description;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @PositiveOrZero(message = "Slots left cannot be negative")
    private Integer slotsLeft = 0;

    private boolean bookingRequired;

    @NotBlank(message = "Offer status is required")
    private String status = "Active";

    public String getActivityId() {
        return activityId;
    }

    public void setActivityId(String activityId) {
        this.activityId = activityId;
    }

    public String getOfferTitle() {
        return offerTitle;
    }

    public void setOfferTitle(String offerTitle) {
        this.offerTitle = offerTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Integer getSlotsLeft() {
        return slotsLeft;
    }

    public void setSlotsLeft(Integer slotsLeft) {
        this.slotsLeft = slotsLeft;
    }

    public boolean isBookingRequired() {
        return bookingRequired;
    }

    public void setBookingRequired(boolean bookingRequired) {
        this.bookingRequired = bookingRequired;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
