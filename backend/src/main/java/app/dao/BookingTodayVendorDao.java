
package app.dao;

import java.time.LocalDate;
import java.util.List;

import app.dto.BookingTodayDto;

public interface BookingTodayVendorDao {

    List<BookingTodayDto> getTodayBookings(
            String vendorId,
            LocalDate date
    );
}
