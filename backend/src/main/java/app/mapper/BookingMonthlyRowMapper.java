package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.response.BookingAnalyticsResponse;

@Component
public class BookingMonthlyRowMapper implements RowMapper<BookingAnalyticsResponse> {

    @Override
    public BookingAnalyticsResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
        BookingAnalyticsResponse response = new BookingAnalyticsResponse();
        try { response.setPeriod(rs.getString("period")); } catch (Exception ignored) {}
        try { response.setTotalBookings(rs.getInt("total_bookings")); } catch (Exception ignored) {}
        try { response.setTotalRevenue(rs.getDouble("total_revenue")); } catch (Exception ignored) {}
        return response;
    }
}
