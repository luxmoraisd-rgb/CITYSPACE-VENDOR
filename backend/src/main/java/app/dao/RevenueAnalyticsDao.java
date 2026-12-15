
package app.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import app.dto.MonthlyRevenueResponse;
import app.dto.YearlyRevenueResponse;

public interface RevenueAnalyticsDao {

    BigDecimal getRevenue(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate);

    Long getTotalBookings(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate);

    Long getTotalCustomers(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate);
 
    List<MonthlyRevenueResponse> getMonthlyRevenue(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate);
    
    List<YearlyRevenueResponse> getYearlyRevenue(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate);
    
}
