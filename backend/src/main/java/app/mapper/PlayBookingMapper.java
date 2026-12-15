package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.PlayBookingListResponse;

@Component
public class PlayBookingMapper
        implements RowMapper<PlayBookingListResponse> {

    @Override
    public PlayBookingListResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PlayBookingListResponse response =
                new PlayBookingListResponse();

        response.setBookingId(rs.getString("booking_id"));
        response.setCustomerName(rs.getString("customer_name"));
        response.setBookingDetails(rs.getString("booking_details"));

        Date bookingDate = rs.getDate("booking_date");

        response.setBookingDate(
                bookingDate != null ? bookingDate.toLocalDate() : null
        );

        response.setAmount(rs.getBigDecimal("amount"));
        response.setStatus(rs.getString("status"));

        return response;
    }
}