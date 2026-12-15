package app.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class DiningOverviewResponse {

    private String vendorId;
    private LocalDate overviewDate;

    private Summary summary;
    private BookingStatistics bookingStatistics;
    private RestaurantStatistics restaurantStatistics;
    private OfferStatistics offerStatistics;

    @Data
    public static class Summary {
        private int totalBookings;
        private int totalTables;
        private int totalCuisines;
        private int totalFacilities;
    }

    @Data
    public static class BookingStatistics {
        private int pending;
        private int confirmed;
        private int cancelled;
        private List<WeeklyBooking> weeklyBookings;
    }

    @Data
    public static class WeeklyBooking {
        private String day;
        private LocalDate date;
        private int count;
    }

    @Data
    public static class RestaurantStatistics {
        private int totalMenuImages;
    }

    @Data
    public static class OfferStatistics {
        private int totalOffers;
        private int activeOffers;
        private int expiredOffers;
    }
}