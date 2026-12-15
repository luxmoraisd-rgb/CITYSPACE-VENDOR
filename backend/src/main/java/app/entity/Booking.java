
package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @Column(name = "booking_id")
    private String bookingId;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "id")
    private String Id;

    @Column(name = "vendor_id")
    private String vendorId;

    @Column(name = "booking_date")
    private String bookingDate;

    @Column(name = "slot_id")
    private String slotId;

    @Column(name = "number_of_guests")
    private int numberOfGuests;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    @Column(name = "attendee_name")
    private String attendeeName;

    @Column(name = "attendee_email")
    private String attendeeEmail;

    @Column(name = "attendee_phone")
    private String attendeePhone;

    @Column(name = "booking_status")
    private String bookingStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Transient
    private String customerName;

    @Transient
    private String customerPhone;

    @Transient
    private String customerEmail;

    @Transient
    private String restaurantName;

    @Transient
    private String restaurantLocation;

    @Transient
    private String tableNumber;

    @Transient
    private String zoneName;

    @Transient
    private String tableAllocationSummary;

    @Transient
    private String allocationStatus;

    @Transient
    private String slotDate;

    @Transient
    private String slotStartTime;

    @Transient
    private String slotEndTime;

    @Transient
    private String slotTiming;

    @Transient
    private String paymentMethod;

    @Transient
    private String paymentApp;

    @Transient
    private String paymentType;

    @Transient
    private String paymentStatus;

    @Transient
    private String razorpayPaymentId;

    @Transient
    private String promoCode;

    @Transient
    private String specialRequests;

    @Transient
    private String upiId;

    @Transient
    private String bookingDetails;
}
