
package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "store_offers")
public class Offer {

    @Id
    private String offerId;
    private String id;
    private String vendorId;

    @Column(name = "offer_name")
    private String offerTitle;
    @Column(name = "description")
    private String offerDescription;

    private String discountType;
    private BigDecimal discountValue;

    private String couponCode;
    private BigDecimal minimumOrderAmount;

    private LocalTime startTime;
    private LocalTime endTime;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    private Boolean validAllDay;
    private Integer slotsLeft;
    private Boolean bookingRequired;

    private String status;

    private LocalDateTime createdAt;
    private String createdBy;

    private LocalDateTime updatedAt;
    private String updatedBy;
}