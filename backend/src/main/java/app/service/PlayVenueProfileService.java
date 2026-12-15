
package app.service;

import app.dto.PlayVenueProfileRequest;
import app.dto.PlayVenueProfileResponse;

public interface PlayVenueProfileService {

    PlayVenueProfileResponse getProfile(String vendorId);

    boolean updateProfile(PlayVenueProfileRequest request);
}
