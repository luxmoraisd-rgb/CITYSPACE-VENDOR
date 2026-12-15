package app.entity;

import java.util.List;

public class PlayAmenitiesSafety {

    private Long id;
    private String vendorId;
    private List<String> amenities;
    private List<String> safetyFeatures;
    private Boolean adultSupervision;
    private String suitableAges;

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

    public List<String> getAmenities() {
        return amenities;
    }

    public void setAmenities(List<String> amenities) {
        this.amenities = amenities;
    }

    public List<String> getSafetyFeatures() {
        return safetyFeatures;
    }

    public void setSafetyFeatures(List<String> safetyFeatures) {
        this.safetyFeatures = safetyFeatures;
    }

    public Boolean getAdultSupervision() {
        return adultSupervision;
    }

    public void setAdultSupervision(Boolean adultSupervision) {
        this.adultSupervision = adultSupervision;
    }

    public String getSuitableAges() {
        return suitableAges;
    }

    public void setSuitableAges(String suitableAges) {
        this.suitableAges = suitableAges;
    }
}