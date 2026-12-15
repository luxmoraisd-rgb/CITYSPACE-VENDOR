package app.dto.response;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingAnalyticsResponse {
    private String period;
    private LocalDate periodStart;
    private Integer totalBookings;
    private Integer confirmed;
    private Integer pending;
    private Integer cancelled;
    private Double totalRevenue;
    private Double totalBookingsPercentage;
    private Double confirmedPercentage;
    private Double pendingPercentage;
    private Double cancelledPercentage;
}
