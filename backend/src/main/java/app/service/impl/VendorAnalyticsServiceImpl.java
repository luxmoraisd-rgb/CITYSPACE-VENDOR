package app.service.impl;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.VendorAnalyticsDao;
import app.dto.response.BookingAnalyticsResponse;
import app.service.VendorAnalyticsService;

@Service
public class VendorAnalyticsServiceImpl implements VendorAnalyticsService {

    @Autowired
    private VendorAnalyticsDao vendorAnalyticsDao;


    // Weekly Booking Analytics
    @Override
    public List<BookingAnalyticsResponse> getWeeklyBookingSummary(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        validateRequest(vendorId, startDate, endDate);

        return vendorAnalyticsDao.getWeeklyBookingSummary(
                vendorId,
                startDate,
                endDate
        );
    }


    // Monthly Booking Analytics
    @Override
    public List<BookingAnalyticsResponse> getMonthlyBookingSummary(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        validateRequest(vendorId, startDate, endDate);

        /*
         * Fetch one additional previous month
         * because we need it for percentage comparison.
         */
        LocalDate queryStartDate = startDate
                .withDayOfMonth(1)
                .minusMonths(1);

        List<BookingAnalyticsResponse> monthlyData =
                vendorAnalyticsDao.getMonthlyBookingSummary(
                        vendorId,
                        queryStartDate,
                        endDate
                );

        // Store monthly data using periodStart as the key
        Map<LocalDate, BookingAnalyticsResponse> monthlyMap =
                new HashMap<>();

        for (BookingAnalyticsResponse data : monthlyData) {
            monthlyMap.put(data.getPeriodStart(), data);
        }

        // Calculate percentage changes
        for (BookingAnalyticsResponse current : monthlyData) {

            // Exclude the additional previous month from the response
            if (current.getPeriodStart().isBefore(
                    startDate.withDayOfMonth(1))) {
                continue;
            }

            LocalDate previousMonthDate = current.getPeriodStart()
                    .minusMonths(1);

            BookingAnalyticsResponse previous =
                    monthlyMap.get(previousMonthDate);

            if (previous != null) {

                current.setTotalBookingsPercentage(
                        calculatePercentage(
                                current.getTotalBookings(),
                                previous.getTotalBookings()
                        )
                );

                current.setConfirmedPercentage(
                        calculatePercentage(
                                current.getConfirmed(),
                                previous.getConfirmed()
                        )
                );

                current.setPendingPercentage(
                        calculatePercentage(
                                current.getPending(),
                                previous.getPending()
                        )
                );

                current.setCancelledPercentage(
                        calculatePercentage(
                                current.getCancelled(),
                                previous.getCancelled()
                        )
                );
            }
        }

        // Return only the requested months
        return monthlyData.stream()
                .filter(data -> !data.getPeriodStart().isBefore(
                        startDate.withDayOfMonth(1)))
                .collect(Collectors.toList());
    }


    // Common validation
    private void validateRequest(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        if (vendorId == null || vendorId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Vendor ID cannot be empty");
        }

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (!startDate.isBefore(endDate)) {
            throw new IllegalArgumentException(
                    "Start date must be earlier than end date");
        }
    }


    // Month-over-month percentage calculation
    private Double calculatePercentage(
            Integer currentValue,
            Integer previousValue) {

        if (previousValue == null || previousValue == 0) {
            return null;
        }

        return ((double) (currentValue - previousValue)
                / previousValue) * 100;
    }
}