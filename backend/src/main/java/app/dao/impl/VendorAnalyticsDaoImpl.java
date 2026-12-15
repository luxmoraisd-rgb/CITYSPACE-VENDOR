package app.dao.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorAnalyticsDao;
import app.dto.response.BookingAnalyticsResponse;
import app.mapper.BookingWeeklyRowMapper;
import app.mapper.BookingMonthlyRowMapper;

@Repository
public class VendorAnalyticsDaoImpl implements VendorAnalyticsDao {

    // ==========================================
    // JDBC TEMPLATE
    // ==========================================

    @Autowired
    private JdbcTemplate jdbcTemplate;


    // ==========================================
    // ROW MAPPERS
    // ==========================================

    @Autowired
    private BookingWeeklyRowMapper bookingWeeklyRowMapper;

    @Autowired
    private BookingMonthlyRowMapper bookingMonthlyRowMapper;


    // ==========================================
    // SQL QUERIES
    // ==========================================

    @Value("${vendor.booking.weekly.trends}")
    private String weeklyBookingTrendsQuery;

    @Value("${vendor.booking.monthly.trends}")
    private String monthlyBookingTrendsQuery;


    // ==========================================
    // WEEKLY BOOKING ANALYTICS
    // ==========================================

    @Override
    public List<BookingAnalyticsResponse> getWeeklyBookingSummary(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.query(
                weeklyBookingTrendsQuery,
                bookingWeeklyRowMapper,
                vendorId,
                startDate,
                endDate
        );
    }


    // ==========================================
    // MONTHLY BOOKING ANALYTICS
    // ==========================================

    @Override
    public List<BookingAnalyticsResponse> getMonthlyBookingSummary(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.query(
                monthlyBookingTrendsQuery,
                bookingMonthlyRowMapper,
                vendorId,
                startDate,
                endDate
        );
    }

}