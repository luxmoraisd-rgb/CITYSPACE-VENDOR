
package app.dao;

import java.util.List;

import app.dto.PlayBookingListRequest;
import app.dto.PlayBookingListResponse;

public interface PlayBookingDao {

    List<PlayBookingListResponse> getBookings(
            PlayBookingListRequest request);
}
