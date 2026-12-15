
package app.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.BookingTodayDto;
import app.service.BookingTodayVendorService;

@RestController
@RequestMapping("/api/vendor/booking")
@CrossOrigin(origins = "http://localhost:5174")
public class BookingTodayVendorController {

    private final BookingTodayVendorService bookingService;

    public BookingTodayVendorController(
            BookingTodayVendorService bookingService) {

        this.bookingService = bookingService;
    }

    @GetMapping("/today")
    public ResponseEntity<?> getTodayBookings(

            @RequestParam String vendorId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        try {

            List<BookingTodayDto> bookings =
                    bookingService.getTodayBookings(
                            vendorId,
                            date
                    );

            return ResponseEntity.ok(bookings);

        } catch (IllegalArgumentException ex) {

            return ResponseEntity
                    .badRequest()
                    .body(ex.getMessage());
        }
    }
}
