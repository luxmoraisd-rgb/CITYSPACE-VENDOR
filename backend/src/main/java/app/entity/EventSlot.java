package app.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "event_slot")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventSlot {
    @Id
    @Column(name = "slot_id")
    private String slotId;

    @Column(nullable = false)
    private String eventId;
    private String slotDate;
    private String slotTime;
    private String endTime;
    private Integer totalCapacity;
    private Integer availableCapacity;
    private String status;

    @Transient
    private String eventName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
