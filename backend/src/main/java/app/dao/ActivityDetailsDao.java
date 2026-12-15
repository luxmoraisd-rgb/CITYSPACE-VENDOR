
package app.dao;

import app.dto.ActivityDetailsRequest;

public interface ActivityDetailsDao {

    int updateActivityDetails(
            String vendorId,
            ActivityDetailsRequest request
    );
}
