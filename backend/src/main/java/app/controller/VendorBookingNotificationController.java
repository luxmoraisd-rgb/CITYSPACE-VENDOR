
package app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.BookingNotificationPreferenceDto;
import app.service.VendorBookingNotificationService;

@RestController
@RequestMapping("/api/vendor/booking-notification-preferences")
public class VendorBookingNotificationController {

    private final VendorBookingNotificationService notificationService;

    public VendorBookingNotificationController(
            VendorBookingNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // GET BOOKING NOTIFICATION PREFERENCES
    @GetMapping
    public ResponseEntity<BookingNotificationPreferenceDto>
            getBookingNotificationPreferences(
                    @RequestParam("vendorId") String vendorId) {

        BookingNotificationPreferenceDto response =
                notificationService.getBookingNotificationPreferences(vendorId);

        return ResponseEntity.ok(response);
    }

    // UPDATE BOOKING NOTIFICATION PREFERENCES
    @PutMapping
    public ResponseEntity<String> updateBookingNotificationPreferences(
            @RequestBody BookingNotificationPreferenceDto dto) {

        boolean updated =
                notificationService.updateBookingNotificationPreferences(dto);

        if (!updated) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Vendor not found or preferences not updated");
        }

        return ResponseEntity.ok(
                "Booking notification preferences updated successfully");
    }
}
