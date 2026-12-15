
package app.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record PlayDetailsRequest(

        String playName,
        String playCategory,
        Integer minimumAge,
        Integer maximumAge,
        Integer capacity,
        String indoorOutdoorType,
        String playDescription,

        String adultSupervisionRequired,
        String firstAidAvailable,
        String trainedStaffAvailable,
        String safetyInstructionsProvided,
        List<String> safetyEquipment,

        String parkingAvailable,
        String restroomsAvailable,
        String foodBeveragesAvailable,
        String seatingWaitingArea,
        String birthdayPartyBookings,
        String lockerFacility,
        String accessibilityInformation,

        String streetAddress,
        String city,
        String area,
        String state,
        String pinCode,
        String meetingPoint,
        BigDecimal latitude,
        BigDecimal longitude,

        Map<String, Object> weeklyAvailability

) {}
