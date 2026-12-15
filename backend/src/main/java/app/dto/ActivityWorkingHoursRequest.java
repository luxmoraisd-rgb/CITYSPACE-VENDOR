
package app.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;

public class ActivityWorkingHoursRequest {

    @NotBlank(message = "Day of week is required")
    private String dayOfWeek;

    private LocalTime openTime;

    private LocalTime closeTime;

    private boolean closed;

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
}
