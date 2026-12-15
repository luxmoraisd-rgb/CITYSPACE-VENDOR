package app.dto;

import lombok.Data;

@Data
public class BranchStatusResponse {

    private String branchId;
    private String branchName;
    private String branchCode;
    private String operationalStatus;
    private String reason;
    private boolean visibleToCustomers;
    private boolean acceptingBookings;

    
}
