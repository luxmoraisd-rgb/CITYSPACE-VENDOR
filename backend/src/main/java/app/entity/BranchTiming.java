package app.entity;

import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "branch_timing")
public class BranchTiming {

    @Id
    @Column(name = "timing_id")
    private String timingId;

    @Column(name = "branch_id")
    private String branchId;

    @Column(name = "vendor_id")
    private String vendorId;

    @Column(name = "day_of_week")
    private String dayOfWeek;

    @Column(name = "opening_time")
    private LocalTime openingTime;

    @Column(name = "closing_time")
    private LocalTime closingTime;

    @Column(name = "is_closed")
    private Boolean isClosed;

    @Column(name = "created_by")
    private String createdBy;
}

