package app.mapper;

import app.dto.PlayDashboardOverviewResponse;
import app.dto.PlayVisitorsByDayDTO;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PlayDashboardOverviewMapper {

    public PlayDashboardOverviewResponse mapResponse(
            Integer bookings,
            Integer capacity,
            String suitableAges,
            String venueType,
            List<PlayVisitorsByDayDTO> visitors) {

        PlayDashboardOverviewResponse response =
                new PlayDashboardOverviewResponse();

        response.setBookings(bookings);
        response.setCapacity(capacity);
        response.setSuitableAges(suitableAges);
        response.setVenueType(venueType);
        response.setVisitorsThisWeek(visitors);

        return response;
    }
}