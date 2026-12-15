
package app.service;

import java.util.List;

import app.dto.PlayBookingListRequest;
import app.dto.PlayBookingListResponse;

public interface PlayBookingService {

    List<PlayBookingListResponse> getBookings(
            PlayBookingListRequest request);
}
