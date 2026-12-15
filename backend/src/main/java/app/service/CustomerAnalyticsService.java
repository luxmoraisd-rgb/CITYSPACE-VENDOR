
package app.service;

import app.dto.CustomerAnalyticsResponse;

public interface CustomerAnalyticsService {

    CustomerAnalyticsResponse getCustomerAnalytics(
            String vendorId, String period);
}
