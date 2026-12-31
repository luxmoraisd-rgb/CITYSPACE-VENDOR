package app.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vendor_activity_details")
public class ActivityDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String vendorId;
    private String activityName;
    private String activityCategory;
    private String mainCategory;
    private String activitySubcategories;
    private String providerType;
    private String suitableAgeRange;
    private Integer minimumParticipants;
    private Integer durationMinutes;
    private Integer maximumParticipants;
    private String activityDescription;
    private String locationType;
    private String streetAddress;
    private String city;
    private String area;
    private String state;
    private String pinCode;
    private String landmark;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String weeklyAvailability;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVendorId() { return vendorId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }

    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }

    public String getActivityCategory() { return activityCategory; }
    public void setActivityCategory(String activityCategory) { this.activityCategory = activityCategory; }

    public String getMainCategory() { return mainCategory; }
    public void setMainCategory(String mainCategory) { this.mainCategory = mainCategory; }

    public String getActivitySubcategories() { return activitySubcategories; }
    public void setActivitySubcategories(String activitySubcategories) { this.activitySubcategories = activitySubcategories; }

    public String getProviderType() { return providerType; }
    public void setProviderType(String providerType) { this.providerType = providerType; }

    public String getSuitableAgeRange() { return suitableAgeRange; }
    public void setSuitableAgeRange(String suitableAgeRange) { this.suitableAgeRange = suitableAgeRange; }

    public Integer getMinimumParticipants() { return minimumParticipants; }
    public void setMinimumParticipants(Integer minimumParticipants) { this.minimumParticipants = minimumParticipants; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public Integer getMaximumParticipants() { return maximumParticipants; }
    public void setMaximumParticipants(Integer maximumParticipants) { this.maximumParticipants = maximumParticipants; }

    public String getActivityDescription() { return activityDescription; }
    public void setActivityDescription(String activityDescription) { this.activityDescription = activityDescription; }

    public String getLocationType() { return locationType; }
    public void setLocationType(String locationType) { this.locationType = locationType; }

    public String getStreetAddress() { return streetAddress; }
    public void setStreetAddress(String streetAddress) { this.streetAddress = streetAddress; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPinCode() { return pinCode; }
    public void setPinCode(String pinCode) { this.pinCode = pinCode; }

    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    public String getWeeklyAvailability() { return weeklyAvailability; }
    public void setWeeklyAvailability(String weeklyAvailability) { this.weeklyAvailability = weeklyAvailability; }
}
