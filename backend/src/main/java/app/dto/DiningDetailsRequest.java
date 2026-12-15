package app.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DiningDetailsRequest(
        String restaurantName,
        String restaurantType,
        String airConditioning,
        BigDecimal tableBookingCharges,
        String businessDescription,
        List<String> cuisineTypes,
        String foodPreference,
        List<String> diningServices,
        String restaurantAddress,
        String city,
        String area,
        String state,
        String pinCode,
        BigDecimal latitude,
        BigDecimal longitude,
        List<Map<String, Object>> tableConfiguration,
        Map<String, Object> openingDaysHours,
        String shortDescription,
        String restaurantLogo
) {
}