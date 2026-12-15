package app.dao;

import java.time.LocalDate;
import java.util.List;

import app.dto.BookingCountsResponse;
import app.dto.BookingStatisticsResponse;

public interface BookingAnalyticsDao {
	
	


    BookingCountsResponse getBookingCounts(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate);

	List<BookingStatisticsResponse> getBookingStatistics(
            String vendorId, String period);
	
}
