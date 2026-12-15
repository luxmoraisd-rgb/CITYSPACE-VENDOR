
package app.dao;

import app.dto.StoreDetailsRequest;

public interface StoreDetailsDao {

    int updateStoreDetails(
            String vendorId,
            StoreDetailsRequest request
    );
}
