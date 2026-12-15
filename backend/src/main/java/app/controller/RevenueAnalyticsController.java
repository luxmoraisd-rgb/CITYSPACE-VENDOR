
package app.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.RevenueAnalyticsResponse;
import app.service.RevenueAnalyticsService;
import app.util.ValidRevenuePeriod;

@RestController
@RequestMapping("/api/vendor/analytics")
@Validated
public class RevenueAnalyticsController {

    private final RevenueAnalyticsService revenueAnalyticsService;

    public RevenueAnalyticsController(
            RevenueAnalyticsService revenueAnalyticsService) {
        this.revenueAnalyticsService = revenueAnalyticsService;
    }

    @GetMapping("/revenue")
    public RevenueAnalyticsResponse getRevenueAnalytics(
            @RequestParam String vendorId,
            @ValidRevenuePeriod
            @RequestParam(defaultValue = "6months") String period) {

        return revenueAnalyticsService.getRevenueAnalytics(
                vendorId, period);
    }
}
