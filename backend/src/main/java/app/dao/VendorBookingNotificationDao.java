
package app.dao;

import app.dto.BookingNotificationPreferenceDto;

public interface VendorBookingNotificationDao {

    BookingNotificationPreferenceDto getBookingNotificationPreferences(
            String vendorId);

    boolean updateBookingNotificationPreferences(
            BookingNotificationPreferenceDto dto,
            String updatedBy);
}
