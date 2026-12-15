package app.dto;

import lombok.Data;

@Data
public class BookingStatisticsResponse {

    private String period;

    private int confirmedBookings;

    private int pendingBookings;

    private int cancelledBookings;

    private int totalBookings;
}