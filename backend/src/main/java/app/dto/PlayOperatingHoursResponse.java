package app.dto;

import java.util.Map;

public class PlayOperatingHoursResponse {

    private String vendorId;
    private Map<String, Object> weeklyAvailability;

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public Map<String, Object> getWeeklyAvailability() {
        return weeklyAvailability;
    }

    public void setWeeklyAvailability(
            Map<String, Object> weeklyAvailability) {
        this.weeklyAvailability = weeklyAvailability;
    }
}