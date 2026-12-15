
package app.dto;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BranchTimingRequest {

    @NotBlank(message = "Day of week is required")
    private String dayOfWeek;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime openingTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime closingTime;

    @NotNull(message = "Closed status is required")
    private Boolean isClosed;

    
}
