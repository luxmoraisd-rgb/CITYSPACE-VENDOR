
package app.service;

import app.dto.PlayDetailsRequest;

public interface PlayDetailsService {

    boolean updatePlayDetails(
            String vendorId,
            PlayDetailsRequest request
    );
}

