
package app.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import lombok.Data;

@Data
public class OfferResponse {

    private String offerId;
    private String id;
    private String offerTitle;
    private String offerDescription;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Boolean validAllDay;
    private Integer slotsLeft;
    private Boolean bookingRequired;
    private String status;
    private LocalDateTime createdAt;

    
}
