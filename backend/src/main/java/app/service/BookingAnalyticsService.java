package app.service;

import app.dto.BookingAnalyticsResponse;

public interface BookingAnalyticsService {
	
	BookingAnalyticsResponse getBookingAnalytics(String vendorId,String period);

}
