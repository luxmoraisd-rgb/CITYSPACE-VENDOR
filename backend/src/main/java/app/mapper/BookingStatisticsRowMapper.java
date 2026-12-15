
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.dto.BookingStatisticsResponse;

public class BookingStatisticsRowMapper
        implements RowMapper<BookingStatisticsResponse> {

    @Override
    public BookingStatisticsResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        BookingStatisticsResponse response =
                new BookingStatisticsResponse();

        response.setPeriod(rs.getString("period"));
        response.setConfirmedBookings(
                rs.getInt("confirmedBookings"));
        response.setPendingBookings(
                rs.getInt("pendingBookings"));
        response.setCancelledBookings(
                rs.getInt("cancelledBookings"));
        response.setTotalBookings(
                rs.getInt("totalBookings"));
        

        return response;
    }
}
