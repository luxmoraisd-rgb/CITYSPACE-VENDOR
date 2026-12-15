package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.BookingTableAllocation;

@Component
public class BookingTableAllocationRowMapper
        implements RowMapper<BookingTableAllocation> {

    @Override
    public BookingTableAllocation mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        BookingTableAllocation allocation =
                new BookingTableAllocation();

        allocation.setBookingTableAllocationId(
                rs.getString("booking_table_allocation_id")
        );

        allocation.setBookingId(
                rs.getString("booking_id")
        );

        allocation.setTableId(
                rs.getString("table_id")
        );

        allocation.setSlotId(
                rs.getString("slot_id")
        );

        allocation.setBookingDate(
                rs.getString("booking_date")
        );

        allocation.setNumberOfGuests(
                rs.getInt("number_of_guests")
        );

        allocation.setBookingStatus(
                rs.getString("booking_status")
        );

        return allocation;
    }
}
