
package app.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vendor_dining_details")
public class DiningDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String vendorId;
    private String restaurantName;
    private String restaurantType;
    private String airConditioning;
    private BigDecimal tableBookingCharges;
    private String businessDescription;
    private String cuisineTypes;
    private String foodPreference;
    private String diningServices;
    private String restaurantAddress;
    private String city;
    private String area;
    private String state;
    private String pinCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String tableConfiguration;
    private String openingDaysHours;
    private String restaurantLogo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getRestaurantType() {
        return restaurantType;
    }

    public void setRestaurantType(String restaurantType) {
        this.restaurantType = restaurantType;
    }

    public String getAirConditioning() {
        return airConditioning;
    }

    public void setAirConditioning(String airConditioning) {
        this.airConditioning = airConditioning;
    }

    public BigDecimal getTableBookingCharges() {
        return tableBookingCharges;
    }

    public void setTableBookingCharges(BigDecimal tableBookingCharges) {
        this.tableBookingCharges = tableBookingCharges;
    }

    public String getBusinessDescription() {
        return businessDescription;
    }

    public void setBusinessDescription(String businessDescription) {
        this.businessDescription = businessDescription;
    }

    public String getCuisineTypes() {
        return cuisineTypes;
    }

    public void setCuisineTypes(String cuisineTypes) {
        this.cuisineTypes = cuisineTypes;
    }

    public String getFoodPreference() {
        return foodPreference;
    }

    public void setFoodPreference(String foodPreference) {
        this.foodPreference = foodPreference;
    }

    public String getDiningServices() {
        return diningServices;
    }

    public void setDiningServices(String diningServices) {
        this.diningServices = diningServices;
    }

    public String getRestaurantAddress() {
        return restaurantAddress;
    }

    public void setRestaurantAddress(String restaurantAddress) {
        this.restaurantAddress = restaurantAddress;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPinCode() {
        return pinCode;
    }

    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public String getTableConfiguration() {
        return tableConfiguration;
    }

    public void setTableConfiguration(String tableConfiguration) {
        this.tableConfiguration = tableConfiguration;
    }

    public String getOpeningDaysHours() {
        return openingDaysHours;
    }

    public void setOpeningDaysHours(String openingDaysHours) {
        this.openingDaysHours = openingDaysHours;
    }

    public String getRestaurantLogo() {
        return restaurantLogo;
    }

    public void setRestaurantLogo(String restaurantLogo) {
        this.restaurantLogo = restaurantLogo;
    }
}
