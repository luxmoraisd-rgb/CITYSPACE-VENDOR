package app.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventOfferDto {

    private String offerId;
    private String eventId;
    private String eventName;

    private String offerTitle;
    private String description;

    private LocalDate startDate;
    private LocalDate endDate;

    private Integer slotsLeft;
    private Boolean bookingRequired;

    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}