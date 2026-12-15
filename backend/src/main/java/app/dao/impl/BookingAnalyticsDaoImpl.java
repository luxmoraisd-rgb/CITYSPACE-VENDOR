
package app.dao.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.BookingAnalyticsDao;
import app.dto.BookingCountsResponse;
import app.dto.BookingStatisticsResponse;
import app.mapper.BookingStatisticsRowMapper;

@Repository
public class BookingAnalyticsDaoImpl implements BookingAnalyticsDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${booking.analytics.counts}")
    private String bookingCountsQuery;

    @Value("${booking.analytics.weekly}")
    private String weeklyBookingsQuery;

    @Value("${booking.analytics.monthly}")
    private String monthlyBookingsQuery;

    @Value("${booking.analytics.yearly}")
    private String yearlyBookingsQuery;

    @Override
    public BookingCountsResponse getBookingCounts(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.queryForObject(
                bookingCountsQuery,
                (rs, rowNum) -> {

                    BookingCountsResponse response =
                            new BookingCountsResponse();

                    response.setTotalBookings(
                            rs.getInt("totalBookings"));

                    response.setConfirmedBookings(
                            rs.getInt("confirmedBookings"));

                    response.setPendingBookings(
                            rs.getInt("pendingBookings"));

                    response.setCancelledBookings(
                            rs.getInt("cancelledBookings"));

                    return response;
                },
                vendorId,
                startDate,
                endDate
        );
    }

    @Override
    public List<BookingStatisticsResponse> getBookingStatistics(
            String vendorId, String period) {

        String query;

        if ("weekly".equalsIgnoreCase(period)) {
            query = weeklyBookingsQuery;

        } else if ("yearly".equalsIgnoreCase(period)) {
            query = yearlyBookingsQuery;

        } else {
            query = monthlyBookingsQuery;
        }

        return jdbcTemplate.query(
                query,
                new BookingStatisticsRowMapper(),
                vendorId
        );
    }
}
