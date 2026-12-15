package app.dto;

import java.time.LocalDateTime;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventPhotoDto {

    private Long photoId;
    private String eventId;

    private String photoName;
    private String photoPath;
    private String fileType;
    private Long fileSize;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}