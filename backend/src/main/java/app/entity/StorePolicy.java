
package app.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "store_policies")
public class StorePolicy {

    @Id
    private String policyId;
    private String vendorId;
    private String policyType;
    private String policyTitle;
    private String policyDescription;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
