package app.dao.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.RevenueAnalyticsDao;
import app.dto.MonthlyRevenueResponse;
import app.dto.YearlyRevenueResponse;

@Repository
public class RevenueAnalyticsDaoImpl implements RevenueAnalyticsDao {

    private final JdbcTemplate jdbcTemplate;

    @Value("${vendor.analytics.revenue.total-revenue-query}")
    private String totalRevenueQuery;

    @Value("${vendor.analytics.revenue.total-bookings-query}")
    private String totalBookingsQuery;

    @Value("${vendor.analytics.revenue.monthly-revenue-query}")
    private String monthlyRevenueQuery;
    
    @Value("${vendor.analytics.revenue.yearly-revenue-query}")
    private String yearlyRevenueQuery;
    
    @Value("${vendor.analytics.revenue.total-customers-query}")
    private String totalCustomersQuery;

    public RevenueAnalyticsDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public BigDecimal getRevenue(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.queryForObject(
                totalRevenueQuery,
                BigDecimal.class,
                vendorId,
                startDate,
                endDate
        );
    }

    @Override
    public Long getTotalBookings(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.queryForObject(
                totalBookingsQuery,
                Long.class,
                vendorId,
                startDate,
                endDate
        );
    }

    @Override
    public List<MonthlyRevenueResponse> getMonthlyRevenue(
            String vendorId,
            LocalDate startMonth,
            LocalDate currentMonth) {

        return jdbcTemplate.query(
                monthlyRevenueQuery,
                (rs, rowNum) -> new MonthlyRevenueResponse(
                        rs.getString("month"),
                        rs.getBigDecimal("revenue")
                ),
                startMonth,
                currentMonth,
                vendorId,
                startMonth,
                currentMonth.plusMonths(1)
        );
    }
		    @Override
		    public List<YearlyRevenueResponse> getYearlyRevenue(
		            String vendorId,
		            LocalDate startDate,
		            LocalDate endDate) {
		
		        return jdbcTemplate.query(
		                yearlyRevenueQuery,
		                (rs, rowNum) -> new YearlyRevenueResponse(
		                        rs.getInt("year"),
		                        rs.getBigDecimal("revenue")
		                ),
		                vendorId,
		                startDate,
		                endDate
		        );
		    }
		    
		    @Override
		    public Long getTotalCustomers(
		            String vendorId,
		            LocalDate startDate,
		            LocalDate endDate) {

		        return jdbcTemplate.queryForObject(
		                totalCustomersQuery,
		                Long.class,
		                vendorId,
		                startDate,
		                endDate
		        );
		    }
}