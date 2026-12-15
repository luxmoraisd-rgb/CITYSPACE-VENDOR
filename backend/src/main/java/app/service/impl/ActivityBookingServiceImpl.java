
package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.ActivityBookingDao;
import app.dto.ActivityBookingResponse;
import app.service.ActivityBookingService;

@Service
public class ActivityBookingServiceImpl
        implements ActivityBookingService {

    private final ActivityBookingDao activityBookingDao;

    public ActivityBookingServiceImpl(
            ActivityBookingDao activityBookingDao) {

        this.activityBookingDao = activityBookingDao;
    }

    @Override
    public List<ActivityBookingResponse> getAllBookings() {

        return activityBookingDao.getAllBookings();
    }

    @Override
    public List<ActivityBookingResponse> getBookingsByActivityId(
            String activityId) {

        return activityBookingDao.getBookingsByActivityId(activityId);
    }

    @Override
    public List<ActivityBookingResponse> getBookingsByVendorId(
            String vendorId) {

        return activityBookingDao.getBookingsByVendorId(vendorId);
    }

}
