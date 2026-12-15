package app.dto;

import lombok.Data;

@Data
public class BranchResponse {

    private String branchId;
    private String vendorId;
    private String vendorName;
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
    private String status;
    private Double latitude;
    private Double longitude;

    
}
