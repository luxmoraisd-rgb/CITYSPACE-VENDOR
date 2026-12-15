package app.dto;

import java.util.List;

public class PlayAmenitiesSafetyRequest {

    private String vendorId;

    private String adultSupervisionRequired;
    private String firstAidAvailable;
    private String trainedStaffAvailable;
    private String safetyInstructionsProvided;
    private List<String> safetyEquipment;

    private String parkingAvailable;
    private String restroomsAvailable;
    private String foodBeveragesAvailable;
    private String seatingWaitingArea;
    private String birthdayPartyBookings;
    private String lockerFacility;
    private String accessibilityInformation;
    private List<String> amenities;
    private String suitableAges;

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getAdultSupervisionRequired() {
        return adultSupervisionRequired;
    }

    public void setAdultSupervisionRequired(String adultSupervisionRequired) {
        this.adultSupervisionRequired = adultSupervisionRequired;
    }

    public String getFirstAidAvailable() {
        return firstAidAvailable;
    }

    public void setFirstAidAvailable(String firstAidAvailable) {
        this.firstAidAvailable = firstAidAvailable;
    }

    public String getTrainedStaffAvailable() {
        return trainedStaffAvailable;
    }

    public void setTrainedStaffAvailable(String trainedStaffAvailable) {
        this.trainedStaffAvailable = trainedStaffAvailable;
    }

    public String getSafetyInstructionsProvided() {
        return safetyInstructionsProvided;
    }

    public void setSafetyInstructionsProvided(String safetyInstructionsProvided) {
        this.safetyInstructionsProvided = safetyInstructionsProvided;
    }

    public List<String> getSafetyEquipment() {
        return safetyEquipment;
    }

    public void setSafetyEquipment(List<String> safetyEquipment) {
        this.safetyEquipment = safetyEquipment;
    }

    public String getParkingAvailable() {
        return parkingAvailable;
    }

    public void setParkingAvailable(String parkingAvailable) {
        this.parkingAvailable = parkingAvailable;
    }

    public String getRestroomsAvailable() {
        return restroomsAvailable;
    }

    public void setRestroomsAvailable(String restroomsAvailable) {
        this.restroomsAvailable = restroomsAvailable;
    }

    public String getFoodBeveragesAvailable() {
        return foodBeveragesAvailable;
    }

    public void setFoodBeveragesAvailable(String foodBeveragesAvailable) {
        this.foodBeveragesAvailable = foodBeveragesAvailable;
    }

    public String getSeatingWaitingArea() {
        return seatingWaitingArea;
    }

    public void setSeatingWaitingArea(String seatingWaitingArea) {
        this.seatingWaitingArea = seatingWaitingArea;
    }

    public String getBirthdayPartyBookings() {
        return birthdayPartyBookings;
    }

    public void setBirthdayPartyBookings(String birthdayPartyBookings) {
        this.birthdayPartyBookings = birthdayPartyBookings;
    }

    public String getLockerFacility() {
        return lockerFacility;
    }

    public void setLockerFacility(String lockerFacility) {
        this.lockerFacility = lockerFacility;
    }

    public String getAccessibilityInformation() {
        return accessibilityInformation;
    }

    public void setAccessibilityInformation(String accessibilityInformation) {
        this.accessibilityInformation = accessibilityInformation;
    }

    public List<String> getAmenities() {
        return amenities;
    }

    public void setAmenities(List<String> amenities) {
        this.amenities = amenities;
    }

    public String getSuitableAges() {
        return suitableAges;
    }

    public void setSuitableAges(String suitableAges) {
        this.suitableAges = suitableAges;
    }
}