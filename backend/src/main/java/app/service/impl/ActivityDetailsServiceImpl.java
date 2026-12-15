
package app.service.impl;

import app.dao.ActivityDetailsDao;
import app.dto.ActivityDetailsRequest;
import app.service.ActivityDetailsService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActivityDetailsServiceImpl
        implements ActivityDetailsService {

    private final ActivityDetailsDao activityDetailsDao;

    public ActivityDetailsServiceImpl(
            ActivityDetailsDao activityDetailsDao) {
        this.activityDetailsDao = activityDetailsDao;
    }

    @Override
    @Transactional
    public boolean updateActivityDetails(
            String vendorId,
            ActivityDetailsRequest request) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException(
                    "Vendor ID is required"
            );
        }

        if (request == null) {
            throw new IllegalArgumentException(
                    "Activity request body is required"
            );
        }

        if (request.activityName() == null
                || request.activityName().isBlank()) {
            throw new IllegalArgumentException(
                    "Activity name is required"
            );
        }

        if (request.minimumParticipants() == null
                || request.maximumParticipants() == null
                || request.minimumParticipants() < 1
                || request.maximumParticipants()
                        < request.minimumParticipants()) {
            throw new IllegalArgumentException(
                    "Invalid participant capacity"
            );
        }

        if (request.durationMinutes() == null
                || request.durationMinutes() < 1) {
            throw new IllegalArgumentException(
                    "Duration must be greater than zero"
            );
        }

        int result = activityDetailsDao.updateActivityDetails(
                vendorId,
                request
        );

        if (result == 0) {
            throw new IllegalArgumentException(
                    "Activity details not found for vendor ID: "
                            + vendorId
            );
        }

        return true;
    }
}
