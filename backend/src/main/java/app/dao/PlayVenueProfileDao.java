
package app.dao;

import app.dto.PlayVenueProfileRequest;
import app.dto.PlayVenueProfileResponse;

public interface PlayVenueProfileDao {

    PlayVenueProfileResponse getProfile(String vendorId);

    int updateProfile(PlayVenueProfileRequest request);
}
