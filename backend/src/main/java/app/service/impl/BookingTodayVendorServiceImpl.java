
package app.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.BookingTodayVendorDao;
import app.dto.BookingTodayDto;
import app.service.BookingTodayVendorService;

@Service
public class BookingTodayVendorServiceImpl
        implements BookingTodayVendorService {

    private final BookingTodayVendorDao bookingDao;

    public BookingTodayVendorServiceImpl(
            BookingTodayVendorDao bookingDao) {

        this.bookingDao = bookingDao;
    }

    @Override
    public List<BookingTodayDto> getTodayBookings(
            String vendorId,
            LocalDate date) {

        if (vendorId == null || vendorId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Vendor ID is required"
            );
        }

        if (date == null) {
            throw new IllegalArgumentException(
                    "Booking date is required"
            );
        }

        return bookingDao.getTodayBookings(
                vendorId.trim(),
                date
        );
    }
}
