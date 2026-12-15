package app.dao;

import app.dto.PlayAmenitiesSafetyRequest;
import app.dto.PlayAmenitiesSafetyResponse;

public interface PlayAmenitiesSafetyDao {

    PlayAmenitiesSafetyResponse getAmenitiesSafety(String vendorId);

    int updateAmenitiesSafety(PlayAmenitiesSafetyRequest request);
}