
package app.dto;

import lombok.Data;

@Data
public class BookingCountsResponse {

    private int totalBookings;
    private int confirmedBookings;
    private int pendingBookings;
    private int cancelledBookings;

}
