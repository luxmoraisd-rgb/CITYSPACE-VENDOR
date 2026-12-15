
package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

import lombok.Data;

@Data
public class Offer {

    private String offerId;
    private String id;
    private String vendorId;

    private String offerTitle;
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