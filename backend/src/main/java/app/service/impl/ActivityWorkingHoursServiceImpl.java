
package app.service.impl;

import java.time.DayOfWeek;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.ActivityWorkingHoursDao;
import app.dto.ActivityWorkingHoursRequest;
import app.dto.ActivityWorkingHoursResponse;
import app.exception.ResourceNotFoundException;
import app.service.ActivityWorkingHoursService;

@Service
public class ActivityWorkingHoursServiceImpl
        implements ActivityWorkingHoursService {

    private final ActivityWorkingHoursDao activityWorkingHoursDao;

    public ActivityWorkingHoursServiceImpl(
            ActivityWorkingHoursDao activityWorkingHoursDao) {
        this.activityWorkingHoursDao = activityWorkingHoursDao;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ActivityWorkingHoursResponse> saveWorkingHours(
            String activityId,
            List<ActivityWorkingHoursRequest> requests) {

        if (activityId == null || activityId.isBlank()) {
            throw new IllegalArgumentException(
                    "Valid activity ID is required.");
        }

        String normalizedActivityId = activityId.trim();

        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException(
                    "Working hours are required.");
        }

        if (requests.size() > 7) {
            throw new IllegalArgumentException(
                    "Working hours cannot contain more than seven days.");
        }

        Set<String> submittedDays = new HashSet<>();

        for (ActivityWorkingHoursRequest request : requests) {

            if (request == null || request.getDayOfWeek() == null) {
                throw new IllegalArgumentException(
                        "Day of week is required.");
            }

            String rawDay = request.getDayOfWeek().trim();
            String day;
            try {
                day = DayOfWeek.valueOf(rawDay.toUpperCase(Locale.ROOT)).name();
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException(
                        "Invalid day: " + rawDay);
            }

            if (!submittedDays.add(day)) {
                throw new IllegalArgumentException(
                        "Duplicate working day: " + day);
            }

            request.setDayOfWeek(day);

            if (!request.isClosed()) {

                if (request.getOpenTime() == null
                        || request.getCloseTime() == null) {
                    throw new IllegalArgumentException(
                            "Opening and closing times are required for "
                            + day);
                }

                if (!request.getCloseTime().isAfter(
                        request.getOpenTime())) {
                    throw new IllegalArgumentException(
                            "Closing time must be after opening time for "
                            + day);
                }
            }
        }

        if (!activityWorkingHoursDao.activityExists(normalizedActivityId)) {
            throw new ResourceNotFoundException(
                    "Activity not found: " + normalizedActivityId);
        }

        return activityWorkingHoursDao.saveWorkingHours(
                normalizedActivityId, requests);
    }

    @Override
    public List<ActivityWorkingHoursResponse> getWorkingHours(
            String activityId) {

        if (activityId == null || activityId.isBlank()) {
            throw new IllegalArgumentException(
                    "Valid activity ID is required.");
        }

        return activityWorkingHoursDao.getWorkingHours(activityId.trim());
    }
}
