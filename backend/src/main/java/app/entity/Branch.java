package app.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.Data;

@Data
@Entity
@Table(name = "branch")
public class Branch {

    @Id
    @Column(name = "branch_id")
    private String branchId;

    @Column(name = "vendor_id")
    private String vendorId;

    private String branchName;
    private String branchCode;
    private String branchManager;
    private String phoneNumber;
    private String email;
    private String branchType;

    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String pincode;

    private Double latitude;
    private Double longitude;

    // Branch approval status
    private String status;

    // Branch operational status
    private String operationalStatus;
    private String statusReason;

    // Operational status audit fields
    private LocalDateTime operationalStatusUpdatedAt;
    private String operationalStatusUpdatedBy;

    // General audit fields
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}

