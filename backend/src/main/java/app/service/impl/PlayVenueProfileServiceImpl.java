
package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.PlayVenueProfileDao;
import app.dto.PlayVenueProfileRequest;
import app.dto.PlayVenueProfileResponse;
import app.service.PlayVenueProfileService;

@Service
public class PlayVenueProfileServiceImpl
        implements PlayVenueProfileService {

    private final PlayVenueProfileDao dao;

    public PlayVenueProfileServiceImpl(PlayVenueProfileDao dao) {
        this.dao = dao;
    }

    @Override
    public PlayVenueProfileResponse getProfile(String vendorId) {
        return dao.getProfile(vendorId);
    }

    @Override
    public boolean updateProfile(PlayVenueProfileRequest request) {
        return dao.updateProfile(request) > 0;
    }
}
