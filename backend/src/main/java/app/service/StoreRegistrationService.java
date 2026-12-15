
package app.service;

import java.util.List;
import java.util.Optional;

import app.entity.StoreRegistration;

public interface StoreRegistrationService {

    // Create Store
    int saveStore(StoreRegistration store);

    // Get All Stores
    List<StoreRegistration> getAllStores();

    // Get Store By Vendor ID
    Optional<StoreRegistration> getStoreByVendorId(String vendorId);

    // Update Store
    int updateStore(StoreRegistration store);

    // Delete Store
    int deleteStore(String vendorId);
}
