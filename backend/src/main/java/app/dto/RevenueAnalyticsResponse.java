
package app.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RevenueAnalyticsResponse {

    private BigDecimal totalRevenue;
    private Double revenueGrowth;

    private Long totalBookings;
    private Double bookingGrowth;

    private Long totalCustomers;
    private Double customerGrowth;

    private List<MonthlyRevenueResponse> monthlyRevenue;
    private List<YearlyRevenueResponse> yearlyRevenue;
}
