
package app.dto;

import java.util.List;
import java.util.Map;

public record ActivityDetailsRequest(
        String activityName,
        String activityCategory,
        String mainCategory,
        List<String> activitySubcategories,
        String providerType,
        String suitableAgeRange,
        Integer minimumParticipants,
        Integer durationMinutes,
        Integer maximumParticipants,
        String activityDescription,
        String locationType,
        String streetAddress,
        String city,
        String area,
        String state,
        String pinCode,
        String meetingPoint,
        Double latitude,
        Double longitude,
        Map<String, Object> weeklyAvailability
) {
}


