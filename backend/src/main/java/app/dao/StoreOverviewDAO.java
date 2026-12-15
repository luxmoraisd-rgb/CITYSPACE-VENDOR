
package app.dao;

import app.entity.StoreOverviewResponse;

public interface StoreOverviewDAO {

    int getTotalProducts(String vendorId);

    int getTotalCategories(String vendorId);

    String getStoreName(String vendorId);

    String getOrderProcessingTime(String vendorId);

    int getDaysOpen(String vendorId);

    StoreOverviewResponse getStoreOverview(String vendorId);
}
