
package app.service;

import app.dto.BookingNotificationPreferenceDto;

public interface VendorBookingNotificationService {

    BookingNotificationPreferenceDto getBookingNotificationPreferences(
            String vendorId);

    boolean updateBookingNotificationPreferences(
            BookingNotificationPreferenceDto dto);
}
