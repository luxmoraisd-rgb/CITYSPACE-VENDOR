
package app.service;

import java.time.LocalDate;
import java.util.List;

import app.dto.BookingTodayDto;

public interface BookingTodayVendorService {

    List<BookingTodayDto> getTodayBookings(
            String vendorId,
            LocalDate date
    );
}
