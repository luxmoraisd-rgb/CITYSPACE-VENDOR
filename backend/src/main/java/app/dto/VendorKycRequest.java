
package app.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Past;

public class VendorKycRequest {

    @NotBlank(message = "Vendor ID is required")
    private String vendorId;

    // Aadhaar Details

    @NotBlank(message = "Aadhaar number is required")
    @Pattern(
        regexp = "^[0-9]{12}$",
        message = "Aadhaar number must contain 12 digits"
    )
    private String aadhaarNumber;

    @NotBlank(message = "Aadhaar name is required")
    private String aadhaarName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    @DateTimeFormat(pattern = "dd-MM-yyyy")
    private LocalDate dateOfBirth;


    // PAN Details

    @NotBlank(message = "PAN number is required")
    @Pattern(
        regexp = "(?i)^[A-Z]{5}[0-9]{4}[A-Z]$",
        message = "Invalid PAN number format"
    )
    private String panNumber;

    @NotBlank(message = "PAN name is required")
    private String panName;


    // Document Uploads

    @NotNull(message = "Aadhaar front document is required")
    private MultipartFile aadhaarFront;

    @NotNull(message = "Aadhaar back document is required")
    private MultipartFile aadhaarBack;

    @NotNull(message = "PAN document is required")
    private MultipartFile panDocument;


    // Getters and Setters

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getAadhaarNumber() {
        return aadhaarNumber;
    }

    public void setAadhaarNumber(String aadhaarNumber) {
        this.aadhaarNumber = aadhaarNumber;
    }

    public String getAadhaarName() {
        return aadhaarName;
    }

    public void setAadhaarName(String aadhaarName) {
        this.aadhaarName = aadhaarName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPanNumber() {
        return panNumber;
    }

    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    public String getPanName() {
        return panName;
    }

    public void setPanName(String panName) {
        this.panName = panName;
    }

    public MultipartFile getAadhaarFront() {
        return aadhaarFront;
    }

    public void setAadhaarFront(MultipartFile aadhaarFront) {
        this.aadhaarFront = aadhaarFront;
    }

    public MultipartFile getAadhaarBack() {
        return aadhaarBack;
    }

    public void setAadhaarBack(MultipartFile aadhaarBack) {
        this.aadhaarBack = aadhaarBack;
    }

    public MultipartFile getPanDocument() {
        return panDocument;
    }

    public void setPanDocument(MultipartFile panDocument) {
        this.panDocument = panDocument;
    }
}
