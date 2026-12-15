
package app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BranchStatusRequest {

    @NotBlank(message = "Operational status is required")
    @Pattern(
        regexp = "ACTIVE|TEMPORARILY_CLOSED|INACTIVE",
        message = "Status must be ACTIVE, TEMPORARILY_CLOSED or INACTIVE"
    )
    private String operationalStatus;

    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;

    
}
