package app.dto;

import java.time.LocalDateTime;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventSlotDto {

    private String slotId;
    private String eventId;

    private String slotDate;
    private String slotTime;

    private Integer totalCapacity;
    private Integer availableCapacity;

    private String status;
    private String endTime;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String eventName;
    private Integer bookedCapacity;
}