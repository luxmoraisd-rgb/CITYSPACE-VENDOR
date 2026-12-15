
package app.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BranchSpecialHoursRequest {

    @NotNull(message = "Special date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate specialDate;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime openingTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime closingTime;

    @NotNull(message = "Closed status is required")
    private Boolean isClosed;

    private String reason;
}
