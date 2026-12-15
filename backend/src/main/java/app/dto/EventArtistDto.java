package app.dto;

import java.time.LocalDateTime;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventArtistDto {

    private Long id;
    private String eventId;

    private String artistName;
    private String artistBio;
    private String artistImage;
    private String highlights;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}