
package app.service.impl;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.BookingAnalyticsDao;
import app.dto.BookingAnalyticsResponse;
import app.dto.BookingCountsResponse;
import app.service.BookingAnalyticsService;
import app.util.AnalyticsUtil;

@Service
public class BookingAnalyticsServiceImpl implements BookingAnalyticsService {

    @Autowired
    private BookingAnalyticsDao bookingAnalyticsDao;

    @Override
    public BookingAnalyticsResponse getBookingAnalytics(
            String vendorId, String period) {

        LocalDate today = LocalDate.now();

        // Calculate current and previous date ranges
        LocalDate currentStart =
                AnalyticsUtil.getCurrentStart(today, period);

        LocalDate currentEnd =
                AnalyticsUtil.getCurrentEnd(currentStart, period);

        LocalDate previousStart =
                AnalyticsUtil.getPreviousStart(currentStart, period);

        LocalDate previousEnd = currentStart;

        // Fetch current period bookings
        BookingCountsResponse current =
                bookingAnalyticsDao.getBookingCounts(
                        vendorId,
                        currentStart,
                        currentEnd);

        // Fetch previous period bookings
        BookingCountsResponse previous =
                bookingAnalyticsDao.getBookingCounts(
                        vendorId,
                        previousStart,
                        previousEnd);

        // Prepare response
        BookingAnalyticsResponse response =
                new BookingAnalyticsResponse();

        // Current booking counts
        response.setTotalBookings(current.getTotalBookings());
        response.setConfirmedBookings(current.getConfirmedBookings());
        response.setPendingBookings(current.getPendingBookings());
        response.setCancelledBookings(current.getCancelledBookings());

        // Calculate growth percentages
        response.setTotalBookingsGrowth(
                AnalyticsUtil.calculateGrowth(
                        current.getTotalBookings(),
                        previous.getTotalBookings()));

        response.setConfirmedBookingsGrowth(
                AnalyticsUtil.calculateGrowth(
                        current.getConfirmedBookings(),
                        previous.getConfirmedBookings()));

        response.setPendingBookingsGrowth(
                AnalyticsUtil.calculateGrowth(
                        current.getPendingBookings(),
                        previous.getPendingBookings()));

        response.setCancelledBookingsGrowth(
                AnalyticsUtil.calculateGrowth(
                        current.getCancelledBookings(),
                        previous.getCancelledBookings()));

        // Fetch chart statistics
        response.setStatistics(
                bookingAnalyticsDao.getBookingStatistics(
                        vendorId, period));

        return response;
    }
}
