
package app.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.RevenueAnalyticsDao;
import app.dto.MonthlyRevenueResponse;
import app.dto.YearlyRevenueResponse;
import app.dto.RevenueAnalyticsResponse;
import app.service.RevenueAnalyticsService;
import app.util.AnalyticsUtil;

@Service
public class RevenueAnalyticsServiceImpl
        implements RevenueAnalyticsService {

    private final RevenueAnalyticsDao revenueAnalyticsDao;

    public RevenueAnalyticsServiceImpl(
            RevenueAnalyticsDao revenueAnalyticsDao) {
        this.revenueAnalyticsDao = revenueAnalyticsDao;
    }

    @Override
    public RevenueAnalyticsResponse getRevenueAnalytics(
            String vendorId, String period) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        int months = AnalyticsUtil.getRevenuePeriodMonths(period);

        LocalDate today = LocalDate.now();

        LocalDate currentStart;
        LocalDate currentEnd;
        LocalDate previousStart;
        LocalDate previousEnd;

        boolean yearly = months == 0;

        if (yearly) {

            // Current year
            currentStart = LocalDate.of(today.getYear(), 1, 1);
            currentEnd = today.plusDays(1);

            // Previous year, same duration
            previousStart = currentStart.minusYears(1);

            long days = ChronoUnit.DAYS.between(
                    currentStart, currentEnd);

            previousEnd = previousStart.plusDays(days);

        } else {

            // Current month values
            currentStart = today.withDayOfMonth(1);
            currentEnd = currentStart.plusMonths(1);

            // Previous 6 or 12 months total
            previousEnd = currentStart;
            previousStart = currentStart.minusMonths(months);
        }

        // Current revenue
        BigDecimal totalRevenue =
                revenueAnalyticsDao.getRevenue(
                        vendorId, currentStart, currentEnd);

        // Current bookings
        Long totalBookings =
                revenueAnalyticsDao.getTotalBookings(
                        vendorId, currentStart, currentEnd);

        // Current customers
        Long totalCustomers =
                revenueAnalyticsDao.getTotalCustomers(
                        vendorId, currentStart, currentEnd);

        // Previous revenue
        BigDecimal previousRevenue =
                revenueAnalyticsDao.getRevenue(
                        vendorId, previousStart, previousEnd);

        // Previous bookings
        Long previousBookings =
                revenueAnalyticsDao.getTotalBookings(
                        vendorId, previousStart, previousEnd);

        // Previous customers
        Long previousCustomers =
                revenueAnalyticsDao.getTotalCustomers(
                        vendorId, previousStart, previousEnd);

        // Growth calculations
        Double revenueGrowth =
                AnalyticsUtil.calculateGrowth(
                        totalRevenue, previousRevenue);

        Double bookingGrowth =
                AnalyticsUtil.calculateGrowth(
                        totalBookings, previousBookings);

        Double customerGrowth =
                AnalyticsUtil.calculateGrowth(
                        totalCustomers, previousCustomers);

        List<MonthlyRevenueResponse> monthlyRevenue =
                new ArrayList<>();

        List<YearlyRevenueResponse> yearlyRevenue =
                new ArrayList<>();

        if (yearly) {

            List<YearlyRevenueResponse> dbRevenue =
                    revenueAnalyticsDao.getYearlyRevenue(
                            vendorId,
                            AnalyticsUtil.getYearlyStartDate(),
                            AnalyticsUtil.getYearlyEndDate());

            yearlyRevenue =
                    AnalyticsUtil.calculateYearlyRevenue(dbRevenue);

        } else {

            LocalDate chartStart =
                    currentStart.minusMonths(months - 1);

            monthlyRevenue =
                    revenueAnalyticsDao.getMonthlyRevenue(
                            vendorId,
                            chartStart,
                            currentStart);
        }

        return new RevenueAnalyticsResponse(
                totalRevenue,
                revenueGrowth,
                totalBookings,
                bookingGrowth,
                totalCustomers,
                customerGrowth,
                monthlyRevenue,
                yearlyRevenue
        );
    }
}
