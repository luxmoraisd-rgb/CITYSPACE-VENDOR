
package app.dto;

import java.util.List;
import lombok.Data;

@Data
public class BookingAnalyticsResponse {

	private int totalBookings;
	private Double totalBookingsGrowth;

	private int confirmedBookings;
	private Double confirmedBookingsGrowth;

	private int pendingBookings;
	private Double pendingBookingsGrowth;

	private int cancelledBookings;
	private Double cancelledBookingsGrowth;

	private List<BookingStatisticsResponse> statistics;}
