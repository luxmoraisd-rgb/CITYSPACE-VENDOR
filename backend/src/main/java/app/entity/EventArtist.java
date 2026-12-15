package app.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "event_artists")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventArtist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String artistName;

    @Column(columnDefinition = "TEXT")
    private String artistBio;

    @Column(length = 500)
    private String artistImage;

    @Column(columnDefinition = "TEXT")
    private String highlights;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}