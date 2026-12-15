package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "event_ticket_category")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventTicketCategory {
    @Id
    @Column(name = "ticket_category_id")
    private String ticketCategoryId;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String tier;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal price;
    private Integer capacity;
    private Integer availableCapacity;
    private Integer personsPerTicket = 1;

    @Column(columnDefinition = "TEXT")
    private String perks;
    private String status;

    @Transient
    private String eventName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
