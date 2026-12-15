package app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import app.dto.BookingAnalyticsResponse;
import app.service.BookingAnalyticsService;
import app.util.ValidAnalyticsPeriod;

@RestController
@RequestMapping("/api/vendor")
@Validated
public class BookingAnalyticsController {

    @Autowired
    private BookingAnalyticsService bookingAnalyticsService;

    @GetMapping("/analytics/bookings")
    public BookingAnalyticsResponse getBookingAnalytics(

            @RequestParam
            @NotBlank(message = "Vendor ID is required")
            String vendorId,

            @ValidAnalyticsPeriod
            @RequestParam(defaultValue = "monthly") String period            ) {
    	

        return bookingAnalyticsService.getBookingAnalytics(
                vendorId, period.toLowerCase());
    }
}