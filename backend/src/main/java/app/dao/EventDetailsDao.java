
package app.dao;

import app.dto.EventDetailsRequest;

public interface EventDetailsDao {

    int updateEventDetails(
            String vendorId,
            EventDetailsRequest request
    );
}
