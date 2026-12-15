package app.service;

import java.time.LocalDate;
import java.util.List;

import app.dto.response.BookingAnalyticsResponse;

public interface VendorAnalyticsService {

    List<BookingAnalyticsResponse> getWeeklyBookingSummary(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<BookingAnalyticsResponse> getMonthlyBookingSummary(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate
    );
}
