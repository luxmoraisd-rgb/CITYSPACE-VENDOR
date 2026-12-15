
package app.dto;

import java.util.List;

public class ActivitiesSettingsResponse {

    private Long vendorCategoryId;
    private ContactInformation contactInformation;
    private BusinessLocation businessLocation;
    private List<BusinessHours> businessHours;
    private String dashboardAccess;

    public Long getVendorCategoryId() {
        return vendorCategoryId;
    }

    public void setVendorCategoryId(Long vendorCategoryId) {
        this.vendorCategoryId = vendorCategoryId;
    }

    public ContactInformation getContactInformation() {
        return contactInformation;
    }

    public void setContactInformation(ContactInformation contactInformation) {
        this.contactInformation = contactInformation;
    }

    public BusinessLocation getBusinessLocation() {
        return businessLocation;
    }

    public void setBusinessLocation(BusinessLocation businessLocation) {
        this.businessLocation = businessLocation;
    }

    public List<BusinessHours> getBusinessHours() {
        return businessHours;
    }

    public void setBusinessHours(List<BusinessHours> businessHours) {
        this.businessHours = businessHours;
    }

    public String getDashboardAccess() {
        return dashboardAccess;
    }

    public void setDashboardAccess(String dashboardAccess) {
        this.dashboardAccess = dashboardAccess;
    }

    public static class ContactInformation {
        private String email;
        private String phone;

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
    }

    public static class BusinessLocation {
        private String address;
        private String city;

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }
    }

    public static class BusinessHours {
        private String day;
        private String openTime;
        private String closeTime;
        private boolean closed;

        public String getDay() {
            return day;
        }

        public void setDay(String day) {
            this.day = day;
        }

        public String getOpenTime() {
            return openTime;
        }

        public void setOpenTime(String openTime) {
            this.openTime = openTime;
        }

        public String getCloseTime() {
            return closeTime;
        }

        public void setCloseTime(String closeTime) {
            this.closeTime = closeTime;
        }

        public boolean isClosed() {
            return closed;
        }

        public void setClosed(boolean closed) {
            this.closed = closed;
        }
    }
}
