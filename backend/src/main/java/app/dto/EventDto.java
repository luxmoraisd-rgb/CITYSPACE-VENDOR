package app.dto;

import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventDto {
    private String eventId;
    private String vendorId;
    private String userId;
    private String eventName;
    private String eventDate;
    private String eventLocation;
    private String eventDescription;
    private List<String> eventImages;
    private String eventTime;
    private String eventStatus;
    private BigDecimal eventPrice;
    private Double latitude;
    private String phoneNo;
    private Double longitude;
    private String categoryId;
    private String categoryName;
    private String subcategoryId;
    private String subcategoryName;
    private Integer durationMinutes;
    private Integer ageLimit;
    private String organizer;
    private String venueName;
    private String address;
    private Long mostVisited;
    private Double rating;
    private String artistName;
    private String artistBio;
    private String artistImage;
    private String artistHighlights;
    private Double vipMultiplier;
    private Double premiumMultiplier;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
