package app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventTicketCategoryDto {

    private String ticketCategoryId;
    private String eventId;
    private String eventName;

    private String tier;
    private BigDecimal price;

    private Integer capacity;
    private Integer availableCapacity;
    private Integer personsPerTicket;

    private String perks;
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}