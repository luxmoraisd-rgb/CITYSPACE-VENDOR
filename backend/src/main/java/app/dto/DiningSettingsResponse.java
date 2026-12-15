package app.dto;

import java.util.List;

import app.entity.TimeSlot;
import lombok.Data;

@Data
public class DiningSettingsResponse {

    private String vendorId;

    private ContactInformation contactInformation;

    private BusinessLocation businessLocation;

    private List<TimeSlot> businessHours;

    private DashboardAccess dashboardAccess;

    @Data
    public static class ContactInformation {
        private String email;
        private String phoneNumber;
    }

    @Data
    public static class BusinessLocation {
        private String address;
    }

    @Data
    public static class DashboardAccess {
        private String accountStatus;
        private String message;
    }
}