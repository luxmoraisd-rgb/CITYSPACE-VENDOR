package app.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventSettingsDto {

    private String vendorId;
    private String vendorName;
    private String businessName;

    private String vendorEmail;
    private String vendorContact;
    private String businessLocation;

    private String operatingHours;
    private String dashboardAccess;
}