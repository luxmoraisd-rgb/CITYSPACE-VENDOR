package app.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "event_guidelines")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventGuidelines {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long guidelineId;

    @Column(nullable = false, unique = true)
    private String eventId;

    @Column(columnDefinition = "TEXT")
    private String inclusions;

    @Column(columnDefinition = "TEXT")
    private String guidelines;

    @Column(columnDefinition = "TEXT")
    private String cancellationPolicy;

    @Column(columnDefinition = "TEXT")
    private String faqs;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
