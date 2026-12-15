
package app.service;

import app.dto.RevenueAnalyticsResponse;

public interface RevenueAnalyticsService {

    RevenueAnalyticsResponse getRevenueAnalytics(
            String vendorId,
            String period);
}