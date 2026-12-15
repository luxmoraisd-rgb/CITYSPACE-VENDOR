
package app.dao;

import java.util.List;

import app.dto.ActivityBookingResponse;

public interface ActivityBookingDao {

    List<ActivityBookingResponse> getAllBookings();

    List<ActivityBookingResponse> getBookingsByActivityId(
            String activityId);

    List<ActivityBookingResponse> getBookingsByVendorId(
            String vendorId);

}
