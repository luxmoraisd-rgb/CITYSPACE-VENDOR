
package app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record EventDetailsRequest(
        String eventName,
        Integer totalEventCapacity,
        String eventDescription,
        List<EventCategoryRequest> eventCategories,
        String eventLocation,
        String city,
        String area,
        String state,
        String pinCode,
        BigDecimal latitude,
        BigDecimal longitude,
        LocalDate startDate,
        LocalDate endDate,
        Integer totalDays,
        LocalTime eventStartTime,
        LocalTime eventEndTime
) {
    public record EventCategoryRequest(
            String category,
            BigDecimal pricePerPerson,
            Integer capacity
    ) {}
}
