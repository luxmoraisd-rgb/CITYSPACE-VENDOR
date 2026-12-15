
package app.service;

import app.entity.StoreOverviewResponse;

public interface StoreOverviewService {

    StoreOverviewResponse getStoreOverview(String vendorId);
}
