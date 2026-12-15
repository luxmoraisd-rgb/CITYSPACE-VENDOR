
package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.PlayBookingDao;
import app.dto.PlayBookingListRequest;
import app.dto.PlayBookingListResponse;
import app.service.PlayBookingService;

@Service
public class PlayBookingServiceImpl
        implements PlayBookingService {

    private final PlayBookingDao dao;

    public PlayBookingServiceImpl(PlayBookingDao dao) {
        this.dao = dao;
    }

    @Override
    public List<PlayBookingListResponse> getBookings(
            PlayBookingListRequest request) {

        return dao.getBookings(request);
    }
}
