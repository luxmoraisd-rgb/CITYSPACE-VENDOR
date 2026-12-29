
package app.entity;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "activities")
public class Activity {

    @Id
    @Column(nullable = false, updatable = false, length = 36)
    private String id;

    @NotBlank(message = "Activity name is required")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String name;

    @NotBlank(message = "Activity category is required")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String category;

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    @Size(max = 1000)
    @Column(length = 1000)
    private String tags;

    @Column
    private Integer duration;

    @Column
    private Integer minParticipants;

    @Column
    private Integer maxParticipants;

    @Column
    private BigDecimal price;

    @Size(max = 200)
    @Column(length = 200)
    private String venue;

    @Size(max = 255)
    @Column(length = 255)
    private String meetingPoint;

    @Size(max = 100)
    @Column(length = 100)
    private String locationType;

    @Column(columnDefinition = "LONGTEXT")
    private String image;
    
    @Column(name = "vendor_id", length = 50)
    private String vendorId;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "date")
    private java.time.LocalDate date;

    @Column(name = "day", length = 20)
    private String day;

    public Activity() {
    }

    @PrePersist
    @PreUpdate
    private void prepareForSave() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }

  
}
