
package app.dto;

import java.util.List;

public class PlayProfileSettingsResponse {

    private String vendorId;
    private String email;
    private String phone;
    private String venueAddress;
    private List<String> businessHours;
    private String dashboardAccess;

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getVenueAddress() {
        return venueAddress;
    }

    public void setVenueAddress(String venueAddress) {
        this.venueAddress = venueAddress;
    }

    public List<String> getBusinessHours() {
        return businessHours;
    }

    public void setBusinessHours(List<String> businessHours) {
        this.businessHours = businessHours;
    }

    public String getDashboardAccess() {
        return dashboardAccess;
    }

    public void setDashboardAccess(String dashboardAccess) {
        this.dashboardAccess = dashboardAccess;
    }
}
