
package app.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class VendorGstRequest {

    @NotBlank(message = "Vendor ID is required")
    private String vendorId;

    @NotBlank(message = "GST number is required")
    @Pattern(regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$", message = "Invalid GST number format")
    private String gstNumber;

    @NotBlank(message = "Legal name is required")
    private String legalName;

    @NotBlank(message = "Business type is required")
    private String businessType;

    @NotBlank(message = "Registration number is required")
    @jakarta.validation.constraints.Size(max = 20, message = "Registration number cannot exceed 20 characters")
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Registration number must contain only letters and numbers")
    private String registrationNumber;
    @NotBlank(message = "Business address is required")
    private String businessAddress;

    @NotNull(message = "GST certificate is required")
    private MultipartFile gstCertificate;

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getGstNumber() {
        return gstNumber;
    }

    public void setGstNumber(String gstNumber) {
        this.gstNumber = gstNumber;
    }

    public String getLegalName() {
        return legalName;
    }

    public void setLegalName(String legalName) {
        this.legalName = legalName;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getBusinessAddress() {
        return businessAddress;
    }

    public void setBusinessAddress(String businessAddress) {
        this.businessAddress = businessAddress;
    }

    public MultipartFile getGstCertificate() {
        return gstCertificate;
    }

    public void setGstCertificate(MultipartFile gstCertificate) {
        this.gstCertificate = gstCertificate;
    }
}
