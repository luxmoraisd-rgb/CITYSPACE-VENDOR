
package app.dao;

import app.dto.PlayDetailsRequest;

public interface PlayDetailsDao {

    int updatePlayDetails(String vendorId, PlayDetailsRequest request);

    boolean existsByVendorId(String vendorId);
}
