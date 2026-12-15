package app.dto;

public class VendorProfileSummaryResponse {

    private VendorKycSummary kycDetails;
    private VendorGstSummary gstDetails;
    private VendorBankSummary bankDetails;

    public VendorKycSummary getKycDetails() {
        return kycDetails;
    }

    public void setKycDetails(VendorKycSummary kycDetails) {
        this.kycDetails = kycDetails;
    }

    public VendorGstSummary getGstDetails() {
        return gstDetails;
    }

    public void setGstDetails(VendorGstSummary gstDetails) {
        this.gstDetails = gstDetails;
    }

    public VendorBankSummary getBankDetails() {
        return bankDetails;
    }

    public void setBankDetails(VendorBankSummary bankDetails) {
        this.bankDetails = bankDetails;
    }
}