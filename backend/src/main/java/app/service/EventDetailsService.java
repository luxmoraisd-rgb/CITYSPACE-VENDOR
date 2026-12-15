
package app.service;

import app.dto.EventDetailsRequest;

public interface EventDetailsService {

    boolean updateEventDetails(
            String vendorId,
            EventDetailsRequest request
    );
}
