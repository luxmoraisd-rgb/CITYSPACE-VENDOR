package app.dto;

import java.time.LocalDateTime;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventGuidelinesDto {

    private Long guidelineId;
    private String eventId;

    private String inclusions;
    private String guidelines;
    private String cancellationPolicy;
    private String faqs;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}