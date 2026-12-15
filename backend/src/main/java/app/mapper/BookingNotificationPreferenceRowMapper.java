
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.BookingNotificationPreferenceDto;

@Component
public class BookingNotificationPreferenceRowMapper
        implements RowMapper<BookingNotificationPreferenceDto> {

    @Override
    public BookingNotificationPreferenceDto mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        BookingNotificationPreferenceDto dto =
                new BookingNotificationPreferenceDto();

        dto.setVendorId(rs.getString("vendor_id"));
        dto.setNewBookingReceived(
                rs.getString("new_booking_received"));
        dto.setBookingConfirmed(
                rs.getString("booking_confirmed"));
        dto.setBookingCancelled(
                rs.getString("booking_cancelled"));
        dto.setBookingRescheduled(
                rs.getString("booking_rescheduled"));
        dto.setBookingReminder(
                rs.getString("booking_reminder"));

        return dto;
    }
}
