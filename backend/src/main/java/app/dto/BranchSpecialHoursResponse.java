
package app.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class BranchSpecialHoursResponse {

    private String specialHoursId;

    private String branchId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate specialDate;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime openingTime;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime closingTime;

    private Boolean isClosed;

    private String reason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
