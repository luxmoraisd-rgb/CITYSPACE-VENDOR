package app.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "event_offer")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventOffer {
    @Id
    @Column(name = "offer_id")
    private String offerId;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String offerTitle;

    @Column(columnDefinition = "TEXT")
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer slotsLeft;
    private Boolean bookingRequired = false;
    private String status;

    @Transient
    private String eventName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
