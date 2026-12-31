package app.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vendor_play_details")
public class PlayDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String vendorId;
    private String playName;
    private String playCategory;
    private Integer minimumAge;
    private Integer maximumAge;
    private Integer capacity;
    private String indoorOutdoorType;
    private String playDescription;

    private String adultSupervisionRequired;
    private String firstAidAvailable;
    private String trainedStaffAvailable;
    private String safetyInstructionsProvided;
    private String safetyEquipment;

    private String parkingAvailable;
    private String restroomsAvailable;
    private String foodAndBeveragesAvailable;
    private String seatingAvailable;
    private String birthdayPartyBookingsAvailable;
    private String lockerFacilityAvailable;
    private String accessibilityInformation;

    private String streetAddress;
    private String city;
    private String area;
    private String state;
    private String pinCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String weeklyAvailability;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVendorId() { return vendorId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }

    public String getPlayName() { return playName; }
    public void setPlayName(String playName) { this.playName = playName; }

    public String getPlayCategory() { return playCategory; }
    public void setPlayCategory(String playCategory) { this.playCategory = playCategory; }

    public Integer getMinimumAge() { return minimumAge; }
    public void setMinimumAge(Integer minimumAge) { this.minimumAge = minimumAge; }

    public Integer getMaximumAge() { return maximumAge; }
    public void setMaximumAge(Integer maximumAge) { this.maximumAge = maximumAge; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getIndoorOutdoorType() { return indoorOutdoorType; }
    public void setIndoorOutdoorType(String indoorOutdoorType) { this.indoorOutdoorType = indoorOutdoorType; }

    public String getPlayDescription() { return playDescription; }
    public void setPlayDescription(String playDescription) { this.playDescription = playDescription; }

    public String getAdultSupervisionRequired() { return adultSupervisionRequired; }
    public void setAdultSupervisionRequired(String value) { this.adultSupervisionRequired = value; }

    public String getFirstAidAvailable() { return firstAidAvailable; }
    public void setFirstAidAvailable(String value) { this.firstAidAvailable = value; }

    public String getTrainedStaffAvailable() { return trainedStaffAvailable; }
    public void setTrainedStaffAvailable(String value) { this.trainedStaffAvailable = value; }

    public String getSafetyInstructionsProvided() { return safetyInstructionsProvided; }
    public void setSafetyInstructionsProvided(String value) { this.safetyInstructionsProvided = value; }

    public String getSafetyEquipment() { return safetyEquipment; }
    public void setSafetyEquipment(String safetyEquipment) { this.safetyEquipment = safetyEquipment; }

    public String getParkingAvailable() { return parkingAvailable; }
    public void setParkingAvailable(String value) { this.parkingAvailable = value; }

    public String getRestroomsAvailable() { return restroomsAvailable; }
    public void setRestroomsAvailable(String value) { this.restroomsAvailable = value; }

    public String getFoodAndBeveragesAvailable() { return foodAndBeveragesAvailable; }
    public void setFoodAndBeveragesAvailable(String value) { this.foodAndBeveragesAvailable = value; }

    public String getSeatingAvailable() { return seatingAvailable; }
    public void setSeatingAvailable(String value) { this.seatingAvailable = value; }

    public String getBirthdayPartyBookingsAvailable() { return birthdayPartyBookingsAvailable; }
    public void setBirthdayPartyBookingsAvailable(String value) { this.birthdayPartyBookingsAvailable = value; }

    public String getLockerFacilityAvailable() { return lockerFacilityAvailable; }
    public void setLockerFacilityAvailable(String value) { this.lockerFacilityAvailable = value; }

    public String getAccessibilityInformation() { return accessibilityInformation; }
    public void setAccessibilityInformation(String value) { this.accessibilityInformation = value; }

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

    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    public String getWeeklyAvailability() { return weeklyAvailability; }
    public void setWeeklyAvailability(String weeklyAvailability) { this.weeklyAvailability = weeklyAvailability; }
}