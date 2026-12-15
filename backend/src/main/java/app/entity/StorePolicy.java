
package app.entity;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class StorePolicy {

    private String policyId;
    private String vendorId;
    private String policyType;
    private String policyTitle;
    private String policyDescription;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
