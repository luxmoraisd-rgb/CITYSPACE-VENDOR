
package app.service;

import app.dto.StoreDetailsRequest;

public interface StoreDetailsService {

    boolean updateStoreDetails(
            String vendorId,
            StoreDetailsRequest request
    );
}
