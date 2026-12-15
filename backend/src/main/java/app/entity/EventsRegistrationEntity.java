package app.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

import app.util.VendorStatus;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "events_registration")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventsRegistrationEntity {

    @Column(name = "category_id", length = 50)
    private String categoryId;

    @Id
    @Column(name = "vendor_id", length = 50)
    private String vendorId;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "registration_type", length = 100)
    private String registrationType;

    @Column(name = "event_name", length = 200)
    private String eventName;

    @Column(name = "total_event_capacity")
    private Integer totalEventCapacity;

    @Column(name = "event_description", length = 2000)
    private String eventDescription;

    @Column(name = "event_location", length = 500)
    private String eventLocation;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "area", length = 150)
    private String area;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "pin_code", length = 10)
    private String pinCode;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "total_days")
    private Integer totalDays;

    @Column(name = "event_start_time")
    private LocalTime eventStartTime;

    @Column(name = "event_end_time")
    private LocalTime eventEndTime;

    @Column(name = "agreement_accepted")
    private Boolean agreementAccepted;

    @Enumerated(EnumType.STRING)
    @Column(name = "vendor_status", nullable = false, length = 20)
    private VendorStatus vendorStatus = VendorStatus.ACTIVE;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void beforeInsert() {

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        if (vendorStatus == null) {
            vendorStatus = VendorStatus.ACTIVE;
        }

        if (agreementAccepted == null) {
            agreementAccepted = false;
        }
    }

    @PreUpdate
    public void beforeUpdate() {
        updatedAt = LocalDateTime.now();
    }
}