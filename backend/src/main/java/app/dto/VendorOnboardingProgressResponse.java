package app.dto;

public class VendorOnboardingProgressResponse {

    private String vendorId;
    private boolean kycCompleted;
    private boolean gstCompleted;
    private boolean bankCompleted;
    private boolean agreementCompleted;
    private boolean profileCompleted;

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public boolean isKycCompleted() {
        return kycCompleted;
    }

    public void setKycCompleted(boolean kycCompleted) {
        this.kycCompleted = kycCompleted;
    }

    public boolean isGstCompleted() {
        return gstCompleted;
    }

    public void setGstCompleted(boolean gstCompleted) {
        this.gstCompleted = gstCompleted;
    }

    public boolean isBankCompleted() {
        return bankCompleted;
    }

    public void setBankCompleted(boolean bankCompleted) {
        this.bankCompleted = bankCompleted;
    }

    public boolean isAgreementCompleted() {
        return agreementCompleted;
    }

    public void setAgreementCompleted(boolean agreementCompleted) {
        this.agreementCompleted = agreementCompleted;
    }

    public boolean isProfileCompleted() {
        return profileCompleted;
    }

    public void setProfileCompleted(boolean profileCompleted) {
        this.profileCompleted = profileCompleted;
    }
}