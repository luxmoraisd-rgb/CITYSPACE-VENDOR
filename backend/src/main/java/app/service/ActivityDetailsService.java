
package app.service;

import app.dto.ActivityDetailsRequest;

public interface ActivityDetailsService {

    boolean updateActivityDetails(
            String vendorId,
            ActivityDetailsRequest request
    );
}
