package app.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class BranchTimingsRequest {

    @NotEmpty(message = "Branch timings are required")
    @Valid
    private List<BranchTimingRequest> timings;

    
}
