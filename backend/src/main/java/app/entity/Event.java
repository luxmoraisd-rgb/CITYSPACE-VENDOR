package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import app.util.StringListJsonConverter;

@Entity
@Data
@Table(name = "event")
public class Event {

    @Id
    @Column(name = "id")
    private String Id;

    private String vendorId;
    private String userId;
    private String eventName;
    private String eventDate;
    private String eventLocation;
    private String eventDescription;

    @Convert(converter = StringListJsonConverter.class)
    @Column(name = "event_images", columnDefinition = "LONGTEXT")
    private List<String> eventImages;
    private String eventTime;

    private String eventStatus;
    private Long mostVisited;

    private BigDecimal eventPrice;
    private Double latitude;
    private String phoneNo;
    private Double longitude;

    private String categoryId;
    private String categoryName;

    // Subcategory details
    private String subcategoryId;
    private String subcategoryName;

    private Integer durationMinutes;
    private Integer ageLimit;
    private String organizer;
    private String venueName;
    private String address;

    // Rating
    private Double rating;

    // Artist details
    private String artistName;
    private String artistBio;
    private String artistImage;
    private String artistHighlights;

    // Ticket pricing multipliers
    private Double vipMultiplier;
    private Double premiumMultiplier;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
