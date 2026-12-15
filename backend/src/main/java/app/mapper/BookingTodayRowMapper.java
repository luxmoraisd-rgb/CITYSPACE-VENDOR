
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.BookingTodayDto;

@Component
public class BookingTodayRowMapper
        implements RowMapper<BookingTodayDto> {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy",
                    Locale.ENGLISH
            );

    @Override
    public BookingTodayDto mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        BookingTodayDto dto = new BookingTodayDto();

        dto.setBookingId(rs.getString("booking_id"));

        dto.setCustomerName(
                rs.getString("customer_name")
        );

        dto.setEventName(
                rs.getString("event_name")
        );

        dto.setNumberOfGuests(
                rs.getInt("number_of_guests")
        );

        java.sql.Date bookingDate =
                rs.getDate("booking_date");

        if (bookingDate != null) {
            dto.setBookingDate(
                    bookingDate.toLocalDate()
                            .format(DATE_FORMATTER)
            );
        }

        dto.setBookingStatus(
                rs.getString("booking_status")
        );

        dto.setAmount(
                rs.getBigDecimal("total_amount")
        );

        return dto;
    }
}
