
package app.service;

import java.util.List;

import app.dto.ActivityBookingResponse;

public interface ActivityBookingService {

    List<ActivityBookingResponse> getAllBookings();

    List<ActivityBookingResponse> getBookingsByActivityId(
            String activityId);

    List<ActivityBookingResponse> getBookingsByVendorId(
            String vendorId);

}
