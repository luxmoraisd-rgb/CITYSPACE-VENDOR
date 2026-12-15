
package app.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Pattern;

import app.dto.CustomerAnalyticsResponse;
import app.service.CustomerAnalyticsService;

@RestController
@RequestMapping("/api/vendor/analytics")
@Validated
public class CustomerAnalyticsController {

    private final CustomerAnalyticsService customerAnalyticsService;

    public CustomerAnalyticsController(
            CustomerAnalyticsService customerAnalyticsService) {
        this.customerAnalyticsService = customerAnalyticsService;
    }

    @GetMapping("/customers")
    public CustomerAnalyticsResponse getCustomerAnalytics(

            @RequestParam String vendorId,

            @RequestParam(defaultValue = "monthly")
            @Pattern(
                regexp = "(?i)weekly|monthly",
                message = "Period must be weekly or monthly"
            )
            String period) {

        return customerAnalyticsService.getCustomerAnalytics(
                vendorId, period);
    }
}
