package app.dto;

import java.time.LocalDate;

public class VendorKycSummary {

    private String aadhaarNumber;
    private String aadhaarName;
    private LocalDate dateOfBirth;
    private String aadhaarFrontDocument;
    private String aadhaarBackDocument;
    private String panNumber;
    private String panName;
    private String panDocument;
    private String status;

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

    public String getAadhaarFrontDocument() {
        return aadhaarFrontDocument;
    }

    public void setAadhaarFrontDocument(String aadhaarFrontDocument) {
        this.aadhaarFrontDocument = aadhaarFrontDocument;
    }

    public String getAadhaarBackDocument() {
        return aadhaarBackDocument;
    }

    public void setAadhaarBackDocument(String aadhaarBackDocument) {
        this.aadhaarBackDocument = aadhaarBackDocument;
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

    public String getPanDocument() {
        return panDocument;
    }

    public void setPanDocument(String panDocument) {
        this.panDocument = panDocument;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}